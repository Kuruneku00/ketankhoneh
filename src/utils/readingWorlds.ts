import { AmbientSoundId, EnvironmentTimePhase, ReadingWorldId, ThemeMode } from '../types';
import { describeWorldTimeStateFa, isRainyNightState } from './environmentTime';

import heroMagicalDark from '../assets/images/grand_library_hero_1797086362295.jpg';
import heroRainyDark from '../assets/images/hero_rainy_library_dark_1797092891573.jpg';
import heroRainyLight from '../assets/images/hero_rainy_library_light_1797092890909.jpg';
import heroClassicDark from '../assets/images/hero_classic_study_dark_1797092891302.jpg';
import heroObservatoryDark from '../assets/images/hero_observatory_dark_1797092891900.jpg';

export interface WorldPaletteTokens {
  bgCanvas: string;
  bgSurface: string;
  bgElevated: string;
  textPrimary: string;
  textSecondary: string;
  accentGold: string;
  accentDanger: string;
  borderHairline: string;
  borderMagical: string;
  borderMagicalInner: string;
  ambientGlow: string;
  secondaryGlow: string;
}

export interface SoundPresetChannel {
  soundId: AmbientSoundId;
  enabledByDefault: boolean;
  defaultVolume: number;
}

export interface ReadingWorldMeta {
  id: ReadingWorldId;
  titleFa: string;
  subtitleFa: string;
  badgeFa: string;
  defaultSoundscape: SoundPresetChannel[];
}

export interface ResolvedReadingWorld extends ReadingWorldMeta {
  theme: ThemeMode;
  timePhase: EnvironmentTimePhase;
  effectiveTimeLabelFa: string;
  heroImg: string;
  heroAlt: string;
  tokens: WorldPaletteTokens;
  envTokens: WorldPaletteTokens;
}

export const AMBIENT_SOUNDS: {
  id: AmbientSoundId;
  titleFa: string;
  descriptionFa: string;
}[] = [
  { id: 'library_quiet', titleFa: 'هوای آرام کتابخانه', descriptionFa: 'سکوت گرم و طنین چوبی فضا' },
  { id: 'rain', titleFa: 'باران', descriptionFa: 'بارش پیوسته باران روی شیشه' },
  { id: 'thunder', titleFa: 'رعد دوردست', descriptionFa: 'غرش ملایم و دوردست ابرها' },
  { id: 'fireplace', titleFa: 'شومینه', descriptionFa: 'گرمای آتش و ترق‌تروق هیزم' },
  { id: 'wind', titleFa: 'نسیم و باد', descriptionFa: 'وزش آرام باد شبانه' },
  { id: 'page_turn', titleFa: 'ورق‌زدن کتاب', descriptionFa: 'صدای نرم ورق‌خوردن کاغذ' },
  { id: 'clock_tick', titleFa: 'تیک‌تاک ساعت', descriptionFa: 'ضرب‌آهنگ آرام ساعت کلاسیک' },
  { id: 'instrumental', titleFa: 'نوای آرام بی‌کلام', descriptionFa: 'هارمونی ملایم و اصیل محیطی' },
];

export const READING_WORLDS: ReadingWorldMeta[] = [
  {
    id: 'magical',
    titleFa: 'کتابخانه جادویی',
    subtitleFa: 'تالار کهن با قفسه‌های بلند چوبی و نور شمع طلایی',
    badgeFa: 'نور شمع',
    defaultSoundscape: [
      { soundId: 'library_quiet', enabledByDefault: true, defaultVolume: 0.45 },
      { soundId: 'fireplace', enabledByDefault: true, defaultVolume: 0.3 },
      { soundId: 'page_turn', enabledByDefault: false, defaultVolume: 0.22 },
      { soundId: 'instrumental', enabledByDefault: false, defaultVolume: 0.25 },
    ],
  },
  {
    id: 'rainy',
    titleFa: 'اتاق مطالعه بارانی',
    subtitleFa: 'پنجره بارانی رو به ابرهای مه‌آلود و نور گرم کهربایی',
    badgeFa: 'بارانی',
    defaultSoundscape: [
      { soundId: 'rain', enabledByDefault: true, defaultVolume: 0.55 },
      { soundId: 'fireplace', enabledByDefault: true, defaultVolume: 0.35 },
      { soundId: 'wind', enabledByDefault: true, defaultVolume: 0.22 },
      { soundId: 'thunder', enabledByDefault: false, defaultVolume: 0.22 },
      { soundId: 'page_turn', enabledByDefault: false, defaultVolume: 0.18 },
    ],
  },
  {
    id: 'classic',
    titleFa: 'مطالعه‌گاه کلاسیک',
    subtitleFa: 'میز بلوط کهن، صندلی چرمی و چراغ مطالعه دانشگاهی',
    badgeFa: 'کلاسیک',
    defaultSoundscape: [
      { soundId: 'library_quiet', enabledByDefault: true, defaultVolume: 0.4 },
      { soundId: 'clock_tick', enabledByDefault: true, defaultVolume: 0.32 },
      { soundId: 'page_turn', enabledByDefault: false, defaultVolume: 0.25 },
      { soundId: 'fireplace', enabledByDefault: false, defaultVolume: 0.25 },
      { soundId: 'instrumental', enabledByDefault: false, defaultVolume: 0.22 },
    ],
  },
  {
    id: 'observatory',
    titleFa: 'رصدخانه شب',
    subtitleFa: 'گنبد شیشه‌ای پرستاره، نیلی نیمه‌شب و تلسکوپ برنجی',
    badgeFa: 'کیهانی',
    defaultSoundscape: [
      { soundId: 'wind', enabledByDefault: true, defaultVolume: 0.42 },
      { soundId: 'library_quiet', enabledByDefault: true, defaultVolume: 0.32 },
      { soundId: 'instrumental', enabledByDefault: false, defaultVolume: 0.28 },
      { soundId: 'page_turn', enabledByDefault: false, defaultVolume: 0.18 },
    ],
  },
];

// Fixed World Environmental Tokens (independent of global Light/Dark mode)
const ENV_MAGICAL: WorldPaletteTokens = {
  bgCanvas: '#17151B',
  bgSurface: '#211D27',
  bgElevated: '#2A2431',
  textPrimary: '#F3EDE4',
  textSecondary: '#B9AFB2',
  accentGold: '#C6A15B',
  accentDanger: '#C76D6D',
  borderHairline: 'rgba(198, 161, 91, 0.20)',
  borderMagical: 'rgba(198, 161, 91, 0.34)',
  borderMagicalInner: 'rgba(198, 161, 91, 0.20)',
  ambientGlow: 'rgba(198, 161, 91, 0.22)',
  secondaryGlow: 'rgba(142, 129, 159, 0.14)',
};

const ENV_RAINY_DAY: WorldPaletteTokens = {
  bgCanvas: '#283543',
  bgSurface: '#314152',
  bgElevated: '#3D5064',
  textPrimary: '#F2F6FA',
  textSecondary: '#C5D4E2',
  accentGold: '#E0A960',
  accentDanger: '#D67A7A',
  borderHairline: 'rgba(174, 197, 218, 0.24)',
  borderMagical: 'rgba(224, 169, 96, 0.34)',
  borderMagicalInner: 'rgba(174, 197, 218, 0.22)',
  ambientGlow: 'rgba(147, 179, 208, 0.26)',
  secondaryGlow: 'rgba(224, 169, 96, 0.18)',
};

const ENV_RAINY_NIGHT: WorldPaletteTokens = {
  bgCanvas: '#10161F',
  bgSurface: '#18212E',
  bgElevated: '#212D3E',
  textPrimary: '#EDF2F7',
  textSecondary: '#A7B6C8',
  accentGold: '#D69F58',
  accentDanger: '#C96F6F',
  borderHairline: 'rgba(159, 180, 201, 0.18)',
  borderMagical: 'rgba(214, 159, 88, 0.30)',
  borderMagicalInner: 'rgba(159, 180, 201, 0.16)',
  ambientGlow: 'rgba(107, 146, 184, 0.24)',
  secondaryGlow: 'rgba(214, 159, 88, 0.15)',
};

const ENV_CLASSIC_DAY: WorldPaletteTokens = {
  bgCanvas: '#211A14',
  bgSurface: '#2D241C',
  bgElevated: '#3A2E24',
  textPrimary: '#F7EFE4',
  textSecondary: '#CEBFA9',
  accentGold: '#D6AF6B',
  accentDanger: '#C9736B',
  borderHairline: 'rgba(214, 175, 107, 0.20)',
  borderMagical: 'rgba(214, 175, 107, 0.32)',
  borderMagicalInner: 'rgba(180, 143, 85, 0.20)',
  ambientGlow: 'rgba(221, 200, 162, 0.22)',
  secondaryGlow: 'rgba(140, 115, 91, 0.16)',
};

const ENV_CLASSIC_NIGHT: WorldPaletteTokens = {
  bgCanvas: '#191410',
  bgSurface: '#241D17',
  bgElevated: '#30261E',
  textPrimary: '#F5ECE0',
  textSecondary: '#C2B29F',
  accentGold: '#CCA35E',
  accentDanger: '#C46C65',
  borderHairline: 'rgba(204, 163, 94, 0.17)',
  borderMagical: 'rgba(204, 163, 94, 0.30)',
  borderMagicalInner: 'rgba(168, 131, 75, 0.18)',
  ambientGlow: 'rgba(204, 163, 94, 0.22)',
  secondaryGlow: 'rgba(140, 115, 91, 0.16)',
};

const ENV_OBSERVATORY: WorldPaletteTokens = {
  bgCanvas: '#0E1222',
  bgSurface: '#161C33',
  bgElevated: '#1F2744',
  textPrimary: '#EEF2FF',
  textSecondary: '#A8B2D1',
  accentGold: '#D9BA73',
  accentDanger: '#CB6E7A',
  borderHairline: 'rgba(157, 142, 214, 0.18)',
  borderMagical: 'rgba(217, 186, 115, 0.30)',
  borderMagicalInner: 'rgba(157, 142, 214, 0.18)',
  ambientGlow: 'rgba(157, 142, 214, 0.24)',
  secondaryGlow: 'rgba(217, 186, 115, 0.16)',
};

const GLOBAL_LIGHT_BASE: WorldPaletteTokens = {
  bgCanvas: '#F3EBDD',
  bgSurface: '#FFF9EF',
  bgElevated: '#FFFFFF',
  textPrimary: '#30251F',
  textSecondary: '#75685F',
  accentGold: '#9A7540',
  accentDanger: '#A84248',
  borderHairline: 'rgba(48, 37, 31, 0.12)',
  borderMagical: 'rgba(154, 117, 64, 0.28)',
  borderMagicalInner: 'rgba(154, 117, 64, 0.16)',
  ambientGlow: 'rgba(214, 168, 90, 0.22)',
  secondaryGlow: 'rgba(181, 142, 84, 0.12)',
};

function resolveGlobalTokens(worldId: ReadingWorldId, theme: ThemeMode, envTokens: WorldPaletteTokens): WorldPaletteTokens {
  if (theme === 'dark') {
    switch (worldId) {
      case 'magical':
        return ENV_MAGICAL;
      case 'rainy':
        return ENV_RAINY_NIGHT;
      case 'classic':
        return ENV_CLASSIC_NIGHT;
      case 'observatory':
        return ENV_OBSERVATORY;
    }
  }
  const worldLightAccents: Record<ReadingWorldId, Partial<WorldPaletteTokens>> = {
    magical: {},
    rainy: { accentGold: '#8E6330', borderMagical: 'rgba(142, 99, 48, 0.26)', ambientGlow: envTokens.ambientGlow, secondaryGlow: envTokens.secondaryGlow },
    classic: { accentGold: '#946B34', borderMagical: 'rgba(148, 107, 52, 0.28)', ambientGlow: envTokens.ambientGlow, secondaryGlow: envTokens.secondaryGlow },
    observatory: { accentGold: '#8B6C39', borderMagical: 'rgba(110, 95, 168, 0.28)', ambientGlow: envTokens.ambientGlow, secondaryGlow: envTokens.secondaryGlow },
  };
  return {
    ...GLOBAL_LIGHT_BASE,
    ...worldLightAccents[worldId],
  };
}

export function resolveWorldConfig(
  worldId: ReadingWorldId,
  theme: ThemeMode,
  timePhase: EnvironmentTimePhase = 'night'
): ResolvedReadingWorld {
  const meta = READING_WORLDS.find((w) => w.id === worldId) ?? READING_WORLDS[0];
  const effectiveTimeLabelFa = describeWorldTimeStateFa(meta.id, timePhase);

  let envTokens: WorldPaletteTokens;
  let heroImg: string;
  let heroAlt: string;
  let effectivePhase: EnvironmentTimePhase = timePhase;

  switch (meta.id) {
    case 'magical':
      envTokens = ENV_MAGICAL;
      heroImg = heroMagicalDark;
      heroAlt = 'تالار کتابخانه جادویی با نور شمع طلایی و قفسه‌های چوبی';
      break;
    case 'rainy': {
      const isNight = isRainyNightState(timePhase);
      envTokens = isNight ? ENV_RAINY_NIGHT : ENV_RAINY_DAY;
      heroImg = isNight ? heroRainyDark : heroRainyLight;
      heroAlt = isNight
        ? 'اتاق مطالعه بارانی در شب با چراغ گرم و آسمان ابری شبانه'
        : 'اتاق مطالعه بارانی در روز ابری با نور ملایم باران و چراغ گرم';
      break;
    }
    case 'classic':
      envTokens = timePhase === 'day' ? ENV_CLASSIC_DAY : ENV_CLASSIC_NIGHT;
      heroImg = heroClassicDark;
      heroAlt = 'مطالعه‌گاه کلاسیک با میز بلوط کهن، صندلی چرمی و چراغ مطالعه';
      break;
    case 'observatory':
      effectivePhase = 'night';
      envTokens = ENV_OBSERVATORY;
      heroImg = heroObservatoryDark;
      heroAlt = 'رصدخانه شب زیر آسمان پرستاره نیمه‌شب';
      break;
  }

  return {
    ...meta,
    theme,
    timePhase: effectivePhase,
    effectiveTimeLabelFa,
    heroImg,
    heroAlt,
    tokens: resolveGlobalTokens(meta.id, theme, envTokens),
    envTokens,
  };
}

export function buildDefaultSoundChannelStates(worldId: ReadingWorldId): {
  enabled: Record<AmbientSoundId, boolean>;
  volume: Record<AmbientSoundId, number>;
} {
  const meta = READING_WORLDS.find((w) => w.id === worldId) ?? READING_WORLDS[0];
  const presetMap = new Map(meta.defaultSoundscape.map((p) => [p.soundId, p]));
  const enabled = {} as Record<AmbientSoundId, boolean>;
  const volume = {} as Record<AmbientSoundId, number>;
  for (const sound of AMBIENT_SOUNDS) {
    const preset = presetMap.get(sound.id);
    enabled[sound.id] = preset?.enabledByDefault ?? false;
    volume[sound.id] = preset?.defaultVolume ?? 0.25;
  }
  return { enabled, volume };
}

export function applyWorldCssVars(
  root: HTMLElement,
  worldId: ReadingWorldId,
  theme: ThemeMode,
  timePhase: EnvironmentTimePhase = 'night'
): void {
  const { tokens, envTokens } = resolveWorldConfig(worldId, theme, timePhase);
  root.style.setProperty('--bg-canvas', tokens.bgCanvas);
  root.style.setProperty('--bg-surface', tokens.bgSurface);
  root.style.setProperty('--bg-elevated', tokens.bgElevated);
  root.style.setProperty('--text-primary', tokens.textPrimary);
  root.style.setProperty('--text-secondary', tokens.textSecondary);
  root.style.setProperty('--accent-gold', tokens.accentGold);
  root.style.setProperty('--accent-danger', tokens.accentDanger);
  root.style.setProperty('--border-hairline', tokens.borderHairline);
  root.style.setProperty('--border-magical', tokens.borderMagical);
  root.style.setProperty('--border-magical-inner', tokens.borderMagicalInner);
  root.style.setProperty('--world-glow', envTokens.ambientGlow);
  root.style.setProperty('--world-secondary-glow', envTokens.secondaryGlow);
  root.style.setProperty('--env-surface', envTokens.bgSurface);
  root.style.setProperty('--env-elevated', envTokens.bgElevated);
  root.style.setProperty('--env-text-primary', envTokens.textPrimary);
  root.style.setProperty('--env-text-secondary', envTokens.textSecondary);
  root.style.setProperty('--env-accent', envTokens.accentGold);
  root.style.setProperty('--env-border', envTokens.borderHairline);
}
