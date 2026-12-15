-- Football Quiz: schéma initial Supabase/PostgreSQL.
-- À appliquer dans un projet Supabase de développement, après revue.
create extension if not exists pgcrypto;

create table if not exists public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  username text unique,
  country_code char(2),
  avatar_key text,
  xp bigint not null default 0 check (xp >= 0),
  coins bigint not null default 0 check (coins >= 0),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.players (
  id uuid primary key default gen_random_uuid(),
  external_id text,
  full_name text not null,
  normalized_name text not null,
  nationality text,
  position text,
  birth_date date,
  current_club text,
  former_clubs text[] not null default '{}',
  biography text,
  image_storage_path text,
  data_status text not null default 'pending' check (data_status in ('pending','verified','rejected')),
  source_name text,
  source_url text,
  last_verified_at timestamptz,
  created_at timestamptz not null default now(),
  unique(source_name, external_id)
);
create index if not exists players_normalized_name_idx on public.players(normalized_name);
create index if not exists players_status_idx on public.players(data_status);

create table if not exists public.game_matches (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  mode text not null default 'mystery_player',
  status text not null check (status in ('started','completed','failed','abandoned')),
  score integer not null default 0 check (score >= 0),
  correct_answers integer not null default 0 check (correct_answers >= 0),
  question_count integer not null default 10 check (question_count > 0),
  duration_seconds integer not null default 0 check (duration_seconds >= 0),
  created_at timestamptz not null default now(),
  completed_at timestamptz
);
create index if not exists game_matches_user_created_idx on public.game_matches(user_id, created_at desc);

create table if not exists public.match_answers (
  id uuid primary key default gen_random_uuid(),
  match_id uuid not null references public.game_matches(id) on delete cascade,
  player_id uuid references public.players(id),
  question_number integer not null check (question_number > 0),
  submitted_answer text,
  is_correct boolean not null default false,
  response_time_ms integer check (response_time_ms >= 0),
  hints_used integer not null default 0 check (hints_used >= 0),
  created_at timestamptz not null default now(),
  unique(match_id, question_number)
);

create table if not exists public.player_collection (
  user_id uuid not null references auth.users(id) on delete cascade,
  player_id uuid not null references public.players(id) on delete cascade,
  discovered_at timestamptz not null default now(),
  primary key(user_id, player_id)
);

create table if not exists public.friendships (
  requester_id uuid not null references auth.users(id) on delete cascade,
  addressee_id uuid not null references auth.users(id) on delete cascade,
  status text not null default 'pending' check (status in ('pending','accepted','blocked')),
  created_at timestamptz not null default now(),
  primary key(requester_id, addressee_id),
  check(requester_id <> addressee_id)
);

alter table public.profiles enable row level security;
alter table public.players enable row level security;
alter table public.game_matches enable row level security;
alter table public.match_answers enable row level security;
alter table public.player_collection enable row level security;
alter table public.friendships enable row level security;

-- Profiles: authenticated users may read public profile fields; only owner may update.
create policy "profiles are readable by authenticated users" on public.profiles
for select to authenticated using (true);
create policy "users insert own profile" on public.profiles
for insert to authenticated with check (auth.uid() = id);
create policy "users update own profile" on public.profiles
for update to authenticated using (auth.uid() = id) with check (auth.uid() = id);

-- Verified football data is readable by everyone, writes are reserved for service-role/admin workflows.
create policy "verified players are readable" on public.players
for select to anon, authenticated using (data_status = 'verified');

create policy "users read own matches" on public.game_matches
for select to authenticated using (auth.uid() = user_id);
create policy "users create own matches" on public.game_matches
for insert to authenticated with check (auth.uid() = user_id);
create policy "users read answers of own matches" on public.match_answers
for select to authenticated using (exists(select 1 from public.game_matches m where m.id = match_id and m.user_id = auth.uid()));
create policy "users read own collection" on public.player_collection
for select to authenticated using (auth.uid() = user_id);
create policy "users add to own collection" on public.player_collection
for insert to authenticated with check (auth.uid() = user_id);
create policy "users remove from own collection" on public.player_collection
for delete to authenticated using (auth.uid() = user_id);
create policy "participants read friendships" on public.friendships
for select to authenticated using (auth.uid() = requester_id or auth.uid() = addressee_id);
create policy "users request friendship" on public.friendships
for insert to authenticated with check (auth.uid() = requester_id);
create policy "participants update friendship" on public.friendships
for update to authenticated using (auth.uid() = requester_id or auth.uid() = addressee_id)
with check (auth.uid() = requester_id or auth.uid() = addressee_id);

-- NOTE: Do not trust client-submitted scores in competitive modes. Add server-side
-- Edge Functions/RPC with authoritative answer validation before enabling ranked play.
