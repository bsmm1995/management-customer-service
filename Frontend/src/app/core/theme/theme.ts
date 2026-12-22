import { definePreset } from '@primeuix/themes';
import Aura from '@primeuix/themes/aura';

const petrol = {
  50: '#eef7f8',
  100: '#d3ebee',
  200: '#a9d6dc',
  300: '#74b9c3',
  400: '#4a9dab',
  500: '#2b7f8e',
  600: '#1d6674',
  700: '#155361',
  800: '#11434f',
  900: '#0d3540',
  950: '#07222a',
};

const ink = {
  0: '#ffffff',
  50: '#f3f6f7',
  100: '#e8edef',
  200: '#d5dde0',
  300: '#b6c3c8',
  400: '#8a9ba1',
  500: '#63757c',
  600: '#4a5a60',
  700: '#36444a',
  800: '#222e33',
  900: '#162024',
  950: '#0c1417',
};

const CONTROL_RADIUS = '10px';
/** Same inline space as the PrimeFlex px-3 of the list footer, so both share their edges. */
const CELL_PADDING = '0.5rem 1rem';

/** Outlined and text buttons keep a 4.5:1 contrast, which the Aura defaults miss. */
const buttons = (danger: string, dangerHover: string, neutral: string, neutralHover: string) => {
  const quiet = (color: string, background: string) => ({
    color,
    hoverBackground: background,
    activeBackground: background,
  });
  return {
    root: {
      danger: {
        background: '{red.700}',
        hoverBackground: '{red.800}',
        activeBackground: '{red.900}',
        borderColor: '{red.700}',
        hoverBorderColor: '{red.800}',
        activeBorderColor: '{red.900}',
        color: '#ffffff',
        hoverColor: '#ffffff',
        activeColor: '#ffffff',
      },
    },
    outlined: {
      danger: { ...quiet(danger, dangerHover), borderColor: danger },
      secondary: { ...quiet(neutral, neutralHover), borderColor: '{surface.400}' },
    },
    text: {
      danger: quiet(danger, dangerHover),
      secondary: quiet(neutral, neutralHover),
    },
  };
};

/** The default messages miss the 4.5:1 contrast on their tinted background. */
const messageColors = Object.fromEntries(
  Object.entries({ info: 'blue', success: 'green', warn: 'yellow', error: 'red' }).map(
    ([severity, hue]) => {
      const color = `light-dark({${hue}.800}, {${hue}.300})`;
      return [severity, { color, outlined: { color }, simple: { color } }];
    },
  ),
);

/**
 * Petrol for actions and cool slate for surfaces. The marigold of the paper ticket lives in
 * styles.scss because it never marks an action.
 */
export const theme = definePreset(Aura, {
  semantic: {
    primary: petrol,
    formField: { paddingY: '0.75rem', paddingX: '0.875rem', borderRadius: CONTROL_RADIUS },
    colorScheme: {
      light: {
        surface: ink,
        primary: {
          color: '{primary.700}',
          contrastColor: '#ffffff',
          hoverColor: '{primary.800}',
          activeColor: '{primary.900}',
        },
        formField: { borderColor: '{surface.400}', invalidBorderColor: '{red.700}' },
        text: { color: '{surface.900}', mutedColor: '{surface.600}' },
      },
      dark: {
        surface: ink,
        primary: {
          color: '{primary.300}',
          contrastColor: '{primary.950}',
          hoverColor: '{primary.200}',
          activeColor: '{primary.100}',
        },
        formField: { borderColor: '{surface.500}', invalidBorderColor: '{red.300}' },
        text: { color: '{surface.100}', mutedColor: '{surface.300}' },
      },
    },
  },
  components: {
    button: {
      root: { borderRadius: CONTROL_RADIUS, paddingY: '0.75rem', paddingX: '1.125rem' },
      colorScheme: {
        light: buttons('{red.700}', '{red.50}', '{surface.700}', '{surface.100}'),
        dark: buttons('{red.300}', '{red.950}', '{surface.100}', '{surface.800}'),
      },
    },
    message: messageColors,
    datatable: {
      headerCell: { color: '{text.muted.color}', padding: CELL_PADDING },
      bodyCell: { padding: CELL_PADDING },
      columnTitle: { fontWeight: '500' },
    },
    paginator: { root: { padding: '0' } },
    tag: {
      colorScheme: {
        light: {
          success: { background: '{green.100}', color: '{green.900}' },
          info: { background: '{sky.100}', color: '{sky.900}' },
          warn: { background: '{amber.100}', color: '{amber.900}' },
          danger: { background: '{red.100}', color: '{red.900}' },
          secondary: { background: '{surface.100}', color: '{surface.800}' },
        },
        dark: {
          success: { background: '{green.900}', color: '{green.100}' },
          info: { background: '{sky.900}', color: '{sky.100}' },
          warn: { background: '{amber.900}', color: '{amber.100}' },
          danger: { background: '{red.900}', color: '{red.100}' },
          secondary: { background: '{surface.700}', color: '{surface.50}' },
        },
      },
    },
  },
});
