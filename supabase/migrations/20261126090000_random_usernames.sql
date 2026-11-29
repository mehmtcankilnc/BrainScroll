-- Random usernames made on the server (BrainScroll 1.1, plan-1.1.md section A).
--
-- Until now the phone invented "redpanda051" (528,000 combinations) and tried up to six times; with many players that runs
-- out. Now one call, assign_random_username(), picks "Adjective + Noun + four digits" from a table of words, skips every
-- name that is taken or contains a blocked word, and saves it. About 190,000 word pairs x 10,000 numbers = 1.9 billion names.
--
-- The word lists are a table (name_word), like blocked_word: add or remove words in the dashboard, no app update needed.
-- Rules that keep a name inside the 16 characters of the username check: adjective at most 5 letters, noun at most 6, four
-- digits (5 + 6 + 4 = 15). Only a-z. 1.0 phones keep working: set_username is untouched.

create table public.name_word (
    kind text not null check (kind in ('adjective', 'noun')),
    word text not null check (word ~ '^[a-z]+$' and length(word) <= case kind when 'adjective' then 5 else 6 end),
    primary key (kind, word)
);
alter table public.name_word enable row level security;
revoke all on public.name_word from anon, authenticated;

insert into public.name_word (kind, word) values
    ('adjective', 'swift'), ('adjective', 'calm'), ('adjective', 'lucky'), ('adjective', 'bold'), ('adjective', 'brave'), ('adjective', 'quick'), ('adjective', 'quiet'), ('adjective', 'smart'), ('adjective', 'sharp'), ('adjective', 'keen'),
    ('adjective', 'wise'), ('adjective', 'witty'), ('adjective', 'happy'), ('adjective', 'jolly'), ('adjective', 'merry'), ('adjective', 'sunny'), ('adjective', 'cozy'), ('adjective', 'snug'), ('adjective', 'warm'), ('adjective', 'cool'),
    ('adjective', 'chill'), ('adjective', 'fresh'), ('adjective', 'crisp'), ('adjective', 'neat'), ('adjective', 'tidy'), ('adjective', 'slick'), ('adjective', 'sleek'), ('adjective', 'soft'), ('adjective', 'fuzzy'), ('adjective', 'silky'),
    ('adjective', 'shiny'), ('adjective', 'zesty'), ('adjective', 'zippy'), ('adjective', 'peppy'), ('adjective', 'perky'), ('adjective', 'sassy'), ('adjective', 'dandy'), ('adjective', 'fancy'), ('adjective', 'regal'), ('adjective', 'noble'),
    ('adjective', 'proud'), ('adjective', 'grand'), ('adjective', 'great'), ('adjective', 'super'), ('adjective', 'mega'), ('adjective', 'ultra'), ('adjective', 'hyper'), ('adjective', 'turbo'), ('adjective', 'rapid'), ('adjective', 'fast'),
    ('adjective', 'agile'), ('adjective', 'spry'), ('adjective', 'vivid'), ('adjective', 'rich'), ('adjective', 'lush'), ('adjective', 'green'), ('adjective', 'blue'), ('adjective', 'red'), ('adjective', 'pink'), ('adjective', 'gold'),
    ('adjective', 'amber'), ('adjective', 'coral'), ('adjective', 'ruby'), ('adjective', 'jade'), ('adjective', 'navy'), ('adjective', 'teal'), ('adjective', 'lime'), ('adjective', 'mint'), ('adjective', 'plum'), ('adjective', 'peach'),
    ('adjective', 'rosy'), ('adjective', 'dusty'), ('adjective', 'misty'), ('adjective', 'foggy'), ('adjective', 'rainy'), ('adjective', 'snowy'), ('adjective', 'windy'), ('adjective', 'icy'), ('adjective', 'hot'), ('adjective', 'cold'),
    ('adjective', 'dry'), ('adjective', 'wet'), ('adjective', 'damp'), ('adjective', 'mossy'), ('adjective', 'leafy'), ('adjective', 'woody'), ('adjective', 'rocky'), ('adjective', 'sandy'), ('adjective', 'salty'), ('adjective', 'sweet'),
    ('adjective', 'sour'), ('adjective', 'spicy'), ('adjective', 'tangy'), ('adjective', 'minty'), ('adjective', 'nutty'), ('adjective', 'fizzy'), ('adjective', 'jumpy'), ('adjective', 'hoppy'), ('adjective', 'dizzy'), ('adjective', 'giddy'),
    ('adjective', 'goofy'), ('adjective', 'silly'), ('adjective', 'funny'), ('adjective', 'comic'), ('adjective', 'zany'), ('adjective', 'wacky'), ('adjective', 'odd'), ('adjective', 'rare'), ('adjective', 'epic'), ('adjective', 'tough'),
    ('adjective', 'hardy'), ('adjective', 'stout'), ('adjective', 'solid'), ('adjective', 'firm'), ('adjective', 'tight'), ('adjective', 'loose'), ('adjective', 'lean'), ('adjective', 'slim'), ('adjective', 'tall'), ('adjective', 'tiny'),
    ('adjective', 'small'), ('adjective', 'big'), ('adjective', 'huge'), ('adjective', 'vast'), ('adjective', 'wide'), ('adjective', 'deep'), ('adjective', 'high'), ('adjective', 'low'), ('adjective', 'long'), ('adjective', 'short'),
    ('adjective', 'round'), ('adjective', 'oval'), ('adjective', 'flat'), ('adjective', 'steep'), ('adjective', 'sheer'), ('adjective', 'pure'), ('adjective', 'clear'), ('adjective', 'clean'), ('adjective', 'still'), ('adjective', 'kind'),
    ('adjective', 'nice'), ('adjective', 'fair'), ('adjective', 'just'), ('adjective', 'true'), ('adjective', 'loyal'), ('adjective', 'real'), ('adjective', 'fine'), ('adjective', 'good'), ('adjective', 'best'), ('adjective', 'prime'),
    ('adjective', 'ideal'), ('adjective', 'elite'), ('adjective', 'ace'), ('adjective', 'top'), ('adjective', 'first'), ('adjective', 'alpha'), ('adjective', 'beta'), ('adjective', 'omega'), ('adjective', 'solar'), ('adjective', 'lunar'),
    ('adjective', 'astro'), ('adjective', 'young'), ('adjective', 'old'), ('adjective', 'new'), ('adjective', 'ready'), ('adjective', 'eager'), ('adjective', 'alert'), ('adjective', 'awake'), ('adjective', 'lazy'), ('adjective', 'wild'),
    ('adjective', 'feral'), ('adjective', 'tame'), ('adjective', 'shy'), ('adjective', 'meek'), ('adjective', 'bland'), ('adjective', 'plain'), ('adjective', 'basic'), ('adjective', 'dull'), ('adjective', 'rusty'), ('adjective', 'chewy'),
    ('adjective', 'gooey'), ('adjective', 'juicy'), ('adjective', 'tasty'), ('adjective', 'yummy'), ('adjective', 'smoky'), ('adjective', 'fiery'), ('adjective', 'burnt'), ('adjective', 'iron'), ('adjective', 'steel'), ('adjective', 'stone'),
    ('adjective', 'gray'), ('adjective', 'grey'), ('adjective', 'white'), ('adjective', 'black'), ('adjective', 'brown'), ('adjective', 'ivory'), ('adjective', 'lilac'), ('adjective', 'mauve'), ('adjective', 'cyan'), ('adjective', 'tan'),
    ('adjective', 'olive'), ('adjective', 'sage'), ('adjective', 'rust'), ('adjective', 'honey'), ('adjective', 'berry'), ('adjective', 'lemon'), ('adjective', 'apple'), ('adjective', 'cocoa'), ('adjective', 'mocha'), ('adjective', 'candy'),
    ('adjective', 'sugar'), ('adjective', 'maple'), ('adjective', 'pine'), ('adjective', 'oak'), ('adjective', 'cedar'), ('adjective', 'birch'), ('adjective', 'daisy'), ('adjective', 'lotus'), ('adjective', 'poppy'), ('adjective', 'tulip'),
    ('adjective', 'fern'), ('adjective', 'moss'), ('adjective', 'reed'), ('adjective', 'cyber'), ('adjective', 'pixel'), ('adjective', 'retro'), ('adjective', 'neon'), ('adjective', 'disco'), ('adjective', 'funky'), ('adjective', 'jazzy'),
    ('adjective', 'punk'), ('adjective', 'indie'), ('adjective', 'pop'), ('adjective', 'noisy'), ('adjective', 'loud'), ('adjective', 'mute'), ('adjective', 'polar'), ('adjective', 'urban'), ('adjective', 'rural'), ('adjective', 'royal'),
    ('adjective', 'magic'), ('adjective', 'sonic'), ('adjective', 'nitro'), ('adjective', 'comet'), ('adjective', 'star'), ('adjective', 'dawn'), ('adjective', 'dusky'), ('adjective', 'satin'), ('adjective', 'wool'), ('adjective', 'linen'),
    ('adjective', 'denim'), ('adjective', 'paper'), ('adjective', 'glass'), ('adjective', 'coal'), ('adjective', 'ember'), ('adjective', 'flame'), ('adjective', 'blaze'), ('adjective', 'spark'), ('adjective', 'glow'), ('adjective', 'glint'),
    ('adjective', 'flash'), ('adjective', 'dash'), ('adjective', 'rush'), ('adjective', 'zoom'), ('adjective', 'zing'), ('adjective', 'zap'), ('adjective', 'boom'), ('adjective', 'snap'), ('adjective', 'click'), ('adjective', 'tick'),
    ('adjective', 'tock'), ('adjective', 'buzz'), ('adjective', 'hum'), ('adjective', 'purr'), ('adjective', 'roar'), ('adjective', 'howl'), ('adjective', 'hoot'), ('adjective', 'chirp'), ('adjective', 'tweet'), ('adjective', 'plush'),
    ('adjective', 'posh'), ('adjective', 'suave'), ('adjective', 'nippy'), ('adjective', 'brisk'), ('adjective', 'hasty'), ('adjective', 'wary'), ('adjective', 'canny'), ('adjective', 'adept'), ('adjective', 'able'), ('adjective', 'handy'),
    ('adjective', 'lucid'), ('adjective', 'logic'), ('adjective', 'exact'), ('adjective', 'blunt'), ('adjective', 'civil'), ('adjective', 'dear'), ('adjective', 'eerie'), ('adjective', 'even'), ('adjective', 'extra'), ('adjective', 'faint'),
    ('adjective', 'fond'), ('adjective', 'frank'), ('adjective', 'gala'), ('adjective', 'grave'), ('adjective', 'gutsy'), ('adjective', 'hale'), ('adjective', 'jumbo'), ('adjective', 'lithe'), ('adjective', 'lofty'), ('adjective', 'major'),
    ('adjective', 'mere'), ('adjective', 'mild'), ('adjective', 'minor'), ('adjective', 'moral'), ('adjective', 'nifty'), ('adjective', 'noted'), ('adjective', 'novel'), ('adjective', 'opal'), ('adjective', 'pearl'), ('adjective', 'sane'),
    ('adjective', 'savvy'), ('adjective', 'sober'), ('adjective', 'sound'), ('adjective', 'stark'), ('adjective', 'stoic'), ('adjective', 'sure'), ('adjective', 'trim'), ('adjective', 'valid'), ('adjective', 'vital'), ('adjective', 'wavy'),
    ('adjective', 'weary'), ('adjective', 'whole'), ('adjective', 'wiry'), ('adjective', 'zen'),
    ('noun', 'panda'), ('noun', 'fox'), ('noun', 'wolf'), ('noun', 'bear'), ('noun', 'tiger'), ('noun', 'lion'), ('noun', 'otter'), ('noun', 'seal'), ('noun', 'whale'), ('noun', 'shark'),
    ('noun', 'eagle'), ('noun', 'hawk'), ('noun', 'falcon'), ('noun', 'owl'), ('noun', 'raven'), ('noun', 'crow'), ('noun', 'robin'), ('noun', 'finch'), ('noun', 'wren'), ('noun', 'swan'),
    ('noun', 'duck'), ('noun', 'goose'), ('noun', 'heron'), ('noun', 'crane'), ('noun', 'stork'), ('noun', 'parrot'), ('noun', 'toucan'), ('noun', 'puffin'), ('noun', 'gecko'), ('noun', 'lizard'),
    ('noun', 'turtle'), ('noun', 'frog'), ('noun', 'toad'), ('noun', 'newt'), ('noun', 'snake'), ('noun', 'cobra'), ('noun', 'python'), ('noun', 'viper'), ('noun', 'gator'), ('noun', 'croc'),
    ('noun', 'moose'), ('noun', 'elk'), ('noun', 'deer'), ('noun', 'bison'), ('noun', 'yak'), ('noun', 'llama'), ('noun', 'camel'), ('noun', 'zebra'), ('noun', 'horse'), ('noun', 'pony'),
    ('noun', 'mule'), ('noun', 'goat'), ('noun', 'sheep'), ('noun', 'lamb'), ('noun', 'cow'), ('noun', 'bull'), ('noun', 'boar'), ('noun', 'pig'), ('noun', 'rabbit'), ('noun', 'hare'),
    ('noun', 'mouse'), ('noun', 'rat'), ('noun', 'vole'), ('noun', 'mole'), ('noun', 'shrew'), ('noun', 'bat'), ('noun', 'koala'), ('noun', 'kiwi'), ('noun', 'lemur'), ('noun', 'monkey'),
    ('noun', 'ape'), ('noun', 'gibbon'), ('noun', 'sloth'), ('noun', 'badger'), ('noun', 'beaver'), ('noun', 'weasel'), ('noun', 'ferret'), ('noun', 'marten'), ('noun', 'lynx'), ('noun', 'puma'),
    ('noun', 'cougar'), ('noun', 'jaguar'), ('noun', 'ocelot'), ('noun', 'hyena'), ('noun', 'jackal'), ('noun', 'dingo'), ('noun', 'coyote'), ('noun', 'husky'), ('noun', 'corgi'), ('noun', 'poodle'),
    ('noun', 'beagle'), ('noun', 'collie'), ('noun', 'pug'), ('noun', 'cat'), ('noun', 'kitten'), ('noun', 'puppy'), ('noun', 'cub'), ('noun', 'fawn'), ('noun', 'foal'), ('noun', 'chick'),
    ('noun', 'calf'), ('noun', 'bee'), ('noun', 'wasp'), ('noun', 'ant'), ('noun', 'beetle'), ('noun', 'moth'), ('noun', 'fly'), ('noun', 'gnat'), ('noun', 'mantis'), ('noun', 'spider'),
    ('noun', 'snail'), ('noun', 'slug'), ('noun', 'worm'), ('noun', 'crab'), ('noun', 'shrimp'), ('noun', 'squid'), ('noun', 'clam'), ('noun', 'oyster'), ('noun', 'prawn'), ('noun', 'eel'),
    ('noun', 'trout'), ('noun', 'salmon'), ('noun', 'cod'), ('noun', 'bass'), ('noun', 'perch'), ('noun', 'pike'), ('noun', 'carp'), ('noun', 'tuna'), ('noun', 'ray'), ('noun', 'skate'),
    ('noun', 'manta'), ('noun', 'marlin'), ('noun', 'guppy'), ('noun', 'koi'), ('noun', 'betta'), ('noun', 'minnow'), ('noun', 'mango'), ('noun', 'apple'), ('noun', 'peach'), ('noun', 'pear'),
    ('noun', 'plum'), ('noun', 'grape'), ('noun', 'lemon'), ('noun', 'lime'), ('noun', 'melon'), ('noun', 'berry'), ('noun', 'cherry'), ('noun', 'banana'), ('noun', 'papaya'), ('noun', 'guava'),
    ('noun', 'fig'), ('noun', 'date'), ('noun', 'olive'), ('noun', 'pecan'), ('noun', 'almond'), ('noun', 'walnut'), ('noun', 'peanut'), ('noun', 'cashew'), ('noun', 'hazel'), ('noun', 'acorn'),
    ('noun', 'bean'), ('noun', 'pea'), ('noun', 'corn'), ('noun', 'rice'), ('noun', 'oat'), ('noun', 'wheat'), ('noun', 'rye'), ('noun', 'barley'), ('noun', 'bread'), ('noun', 'toast'),
    ('noun', 'bagel'), ('noun', 'donut'), ('noun', 'muffin'), ('noun', 'cookie'), ('noun', 'cake'), ('noun', 'pie'), ('noun', 'tart'), ('noun', 'waffle'), ('noun', 'candy'), ('noun', 'fudge'),
    ('noun', 'toffee'), ('noun', 'mint'), ('noun', 'cocoa'), ('noun', 'mocha'), ('noun', 'latte'), ('noun', 'tea'), ('noun', 'coffee'), ('noun', 'honey'), ('noun', 'jam'), ('noun', 'syrup'),
    ('noun', 'sugar'), ('noun', 'salt'), ('noun', 'pepper'), ('noun', 'basil'), ('noun', 'thyme'), ('noun', 'sage'), ('noun', 'ginger'), ('noun', 'garlic'), ('noun', 'onion'), ('noun', 'leek'),
    ('noun', 'carrot'), ('noun', 'beet'), ('noun', 'radish'), ('noun', 'turnip'), ('noun', 'potato'), ('noun', 'tomato'), ('noun', 'pickle'), ('noun', 'taco'), ('noun', 'nacho'), ('noun', 'pizza'),
    ('noun', 'pasta'), ('noun', 'noodle'), ('noun', 'ramen'), ('noun', 'sushi'), ('noun', 'curry'), ('noun', 'salad'), ('noun', 'soup'), ('noun', 'stew'), ('noun', 'river'), ('noun', 'lake'),
    ('noun', 'pond'), ('noun', 'brook'), ('noun', 'creek'), ('noun', 'stream'), ('noun', 'ocean'), ('noun', 'sea'), ('noun', 'bay'), ('noun', 'cove'), ('noun', 'reef'), ('noun', 'beach'),
    ('noun', 'dune'), ('noun', 'cliff'), ('noun', 'canyon'), ('noun', 'valley'), ('noun', 'hill'), ('noun', 'peak'), ('noun', 'ridge'), ('noun', 'mesa'), ('noun', 'cave'), ('noun', 'grove'),
    ('noun', 'forest'), ('noun', 'meadow'), ('noun', 'field'), ('noun', 'jungle'), ('noun', 'desert'), ('noun', 'island'), ('noun', 'delta'), ('noun', 'cloud'), ('noun', 'storm'), ('noun', 'breeze'),
    ('noun', 'gust'), ('noun', 'wind'), ('noun', 'rain'), ('noun', 'snow'), ('noun', 'frost'), ('noun', 'mist'), ('noun', 'fog'), ('noun', 'dew'), ('noun', 'hail'), ('noun', 'bolt'),
    ('noun', 'flame'), ('noun', 'ember'), ('noun', 'spark'), ('noun', 'glow'), ('noun', 'shade'), ('noun', 'shadow'), ('noun', 'sunset'), ('noun', 'dawn'), ('noun', 'dusk'), ('noun', 'moon'),
    ('noun', 'star'), ('noun', 'comet'), ('noun', 'meteor'), ('noun', 'planet'), ('noun', 'orbit'), ('noun', 'galaxy'), ('noun', 'nebula'), ('noun', 'quasar'), ('noun', 'pulsar'), ('noun', 'cosmos'),
    ('noun', 'rocket'), ('noun', 'lander'), ('noun', 'rover'), ('noun', 'probe'), ('noun', 'saturn'), ('noun', 'mars'), ('noun', 'venus'), ('noun', 'pluto'), ('noun', 'titan'), ('noun', 'europa'),
    ('noun', 'luna'), ('noun', 'sol'), ('noun', 'nova'), ('noun', 'astro'), ('noun', 'alien'), ('noun', 'rook'), ('noun', 'bishop'), ('noun', 'knight'), ('noun', 'pawn'), ('noun', 'queen'),
    ('noun', 'king'), ('noun', 'tile'), ('noun', 'block'), ('noun', 'brick'), ('noun', 'cube'), ('noun', 'dice'), ('noun', 'card'), ('noun', 'joker'), ('noun', 'ace'), ('noun', 'token'),
    ('noun', 'chip'), ('noun', 'coin'), ('noun', 'gem'), ('noun', 'jewel'), ('noun', 'pearl'), ('noun', 'opal'), ('noun', 'ruby'), ('noun', 'jade'), ('noun', 'amber'), ('noun', 'topaz'),
    ('noun', 'onyx'), ('noun', 'agate'), ('noun', 'quartz'), ('noun', 'puzzle'), ('noun', 'riddle'), ('noun', 'maze'), ('noun', 'quest'), ('noun', 'logic'), ('noun', 'cipher'), ('noun', 'code'),
    ('noun', 'enigma'), ('noun', 'trivia'), ('noun', 'ladder'), ('noun', 'lever'), ('noun', 'gear'), ('noun', 'cog'), ('noun', 'spring'), ('noun', 'dial'), ('noun', 'switch'), ('noun', 'button'),
    ('noun', 'key'), ('noun', 'lock'), ('noun', 'gate'), ('noun', 'bridge'), ('noun', 'tower'), ('noun', 'castle'), ('noun', 'fort'), ('noun', 'keep'), ('noun', 'shield'), ('noun', 'sword'),
    ('noun', 'arrow'), ('noun', 'bow'), ('noun', 'lance'), ('noun', 'spear'), ('noun', 'dagger'), ('noun', 'axe'), ('noun', 'hammer'), ('noun', 'anvil'), ('noun', 'forge'), ('noun', 'kite'),
    ('noun', 'drum'), ('noun', 'guitar'), ('noun', 'piano'), ('noun', 'flute'), ('noun', 'harp'), ('noun', 'banjo'), ('noun', 'violin'), ('noun', 'cello'), ('noun', 'horn'), ('noun', 'tuba'),
    ('noun', 'bell'), ('noun', 'chime'), ('noun', 'gong'), ('noun', 'lyre'), ('noun', 'synth'), ('noun', 'beat'), ('noun', 'rhythm'), ('noun', 'melody'), ('noun', 'tune'), ('noun', 'song'),
    ('noun', 'chord'), ('noun', 'note'), ('noun', 'treble'), ('noun', 'album'), ('noun', 'vinyl'), ('noun', 'boat'), ('noun', 'ship'), ('noun', 'canoe'), ('noun', 'kayak'), ('noun', 'raft'),
    ('noun', 'sail'), ('noun', 'anchor'), ('noun', 'wheel'), ('noun', 'tire'), ('noun', 'engine'), ('noun', 'motor'), ('noun', 'jet'), ('noun', 'plane'), ('noun', 'glider'), ('noun', 'drone'),
    ('noun', 'blimp'), ('noun', 'train'), ('noun', 'tram'), ('noun', 'bus'), ('noun', 'taxi'), ('noun', 'bike'), ('noun', 'cart'), ('noun', 'wagon'), ('noun', 'sled'), ('noun', 'ski'),
    ('noun', 'surf'), ('noun', 'board'), ('noun', 'paddle'), ('noun', 'oar'), ('noun', 'helm'), ('noun', 'map'), ('noun', 'atlas'), ('noun', 'globe'), ('noun', 'torch'), ('noun', 'candle'),
    ('noun', 'lamp'), ('noun', 'bulb'), ('noun', 'prism'), ('noun', 'lens'), ('noun', 'mirror'), ('noun', 'clock'), ('noun', 'timer'), ('noun', 'gadget'), ('noun', 'robot'), ('noun', 'droid'),
    ('noun', 'bot'), ('noun', 'pixel'), ('noun', 'byte'), ('noun', 'laser'), ('noun', 'beam'), ('noun', 'signal'), ('noun', 'wave'), ('noun', 'pulse'), ('noun', 'echo'), ('noun', 'hat'),
    ('noun', 'cap'), ('noun', 'scarf'), ('noun', 'glove'), ('noun', 'boot'), ('noun', 'shoe'), ('noun', 'sock'), ('noun', 'coat'), ('noun', 'cape'), ('noun', 'robe'), ('noun', 'vest'),
    ('noun', 'belt'), ('noun', 'badge'), ('noun', 'ribbon'), ('noun', 'tent'), ('noun', 'cabin'), ('noun', 'shed'), ('noun', 'barn'), ('noun', 'mill'), ('noun', 'farm'), ('noun', 'garden'),
    ('noun', 'vine'), ('noun', 'leaf'), ('noun', 'branch'), ('noun', 'twig'), ('noun', 'root'), ('noun', 'seed'), ('noun', 'sprout'), ('noun', 'bloom'), ('noun', 'petal'), ('noun', 'bud'),
    ('noun', 'flower'), ('noun', 'rose'), ('noun', 'lily'), ('noun', 'daisy'), ('noun', 'tulip'), ('noun', 'poppy'), ('noun', 'lotus'), ('noun', 'orchid'), ('noun', 'iris'), ('noun', 'violet'),
    ('noun', 'clover'), ('noun', 'fern'), ('noun', 'moss'), ('noun', 'reed'), ('noun', 'bamboo'), ('noun', 'cactus'), ('noun', 'palm'), ('noun', 'pine'), ('noun', 'oak'), ('noun', 'maple'),
    ('noun', 'birch'), ('noun', 'cedar'), ('noun', 'willow'), ('noun', 'elm'), ('noun', 'ash'), ('noun', 'fir'), ('noun', 'yew'), ('noun', 'wizard'), ('noun', 'witch'), ('noun', 'elf'),
    ('noun', 'dwarf'), ('noun', 'giant'), ('noun', 'troll'), ('noun', 'ogre'), ('noun', 'dragon'), ('noun', 'drake'), ('noun', 'sphinx'), ('noun', 'hydra'), ('noun', 'kraken'), ('noun', 'golem'),
    ('noun', 'sprite'), ('noun', 'fairy'), ('noun', 'pixie'), ('noun', 'gnome'), ('noun', 'imp'), ('noun', 'ninja'), ('noun', 'pirate'), ('noun', 'sailor'), ('noun', 'pilot'), ('noun', 'rider'),
    ('noun', 'ranger'), ('noun', 'scout'), ('noun', 'hunter'), ('noun', 'archer'), ('noun', 'mage'), ('noun', 'monk'), ('noun', 'bard'), ('noun', 'druid'), ('noun', 'hero'), ('noun', 'champ'),
    ('noun', 'chief'), ('noun', 'artist'), ('noun', 'poet'), ('noun', 'writer'), ('noun', 'author'), ('noun', 'baker'), ('noun', 'cook'), ('noun', 'chef'), ('noun', 'brewer'), ('noun', 'miner'),
    ('noun', 'smith'), ('noun', 'tailor'), ('noun', 'weaver'), ('noun', 'potter'), ('noun', 'carver')
on conflict do nothing;

-- Names that would pass for the app or its staff cannot be taken by hand or drawn by chance ("brainscroll", "moderator" and
-- "admin" are in the list since the first migration). Matched as a part of the name, like every blocked word.
insert into public.blocked_word (word) values
    ('support'), ('official'), ('helpdesk'), ('staff'), ('sysop')
on conflict (word) do nothing;

-- Gives a member who has no username one made of two words and four digits, and returns the profile. A member who already
-- has a name keeps it (nothing changes). A name that is taken (also by a call at the same moment) or contains a blocked word
-- is replaced by another one inside the loop. Errors: PT403 anonymous, PT409 when no free name was found (practically never).
create function public.assign_random_username()
    returns jsonb
    language plpgsql
    security definer
    set search_path = ''
as $$
declare
    uid     uuid := public.current_member();
    n_adj   integer;
    n_noun  integer;
    adj     text;
    noun    text;
    name    text;
begin
    if exists (select 1 from public.profile where user_id = uid) then
        return public.get_my_profile();
    end if;

    select count(*) into n_adj from public.name_word where kind = 'adjective';
    select count(*) into n_noun from public.name_word where kind = 'noun';
    if n_adj = 0 or n_noun = 0 then
        raise exception 'no name words' using errcode = 'PT409';
    end if;

    for i in 1..60 loop
        select word into adj from public.name_word where kind = 'adjective' order by word offset floor(random() * n_adj)::integer limit 1;
        select word into noun from public.name_word where kind = 'noun' order by word offset floor(random() * n_noun)::integer limit 1;
        name := initcap(adj) || initcap(noun) || lpad(floor(random() * 10000)::integer::text, 4, '0');
        continue when public.username_blocked(name);
        begin
            -- Two calls of the same player at once: the second finds the row of the first and changes nothing.
            insert into public.profile (user_id, username, invite_code)
            values (uid, name, public.new_invite_code())
            on conflict (user_id) do nothing;
            return public.get_my_profile();
        exception when unique_violation then
            -- The name is taken: draw another.
            null;
        end;
    end loop;
    raise exception 'no free username' using errcode = 'PT409';
end;
$$;

revoke all on function public.assign_random_username() from public, anon, authenticated;
grant execute on function public.assign_random_username() to authenticated;
