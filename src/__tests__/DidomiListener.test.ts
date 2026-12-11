// Mocked NativeEventEmitter
jest.mock('react-native/Libraries/EventEmitter/NativeEventEmitter');

// Mock the spec module so TurboModuleRegistry.getEnforcing doesn't throw in unit tests
jest.mock('../specs/NativeDidomi', () => ({
  __esModule: true,
  default: {
    addListener: jest.fn(),
    removeListeners: jest.fn(),
    syncAcknowledged: jest.fn(),
    removeSyncAcknowledgedCallback: jest.fn(),
  },
}));

import { DidomiListener } from '../DidomiListener';
import { DidomiEventType } from '../DidomiTypes';

describe('test add listener', () => {
  it('add listener', () => {
    DidomiListener.addEventListener(DidomiEventType.READY, () => {});
    expect(DidomiListener.listeners.size).toBe(1);
    expect(DidomiListener.listeners.get(DidomiEventType.READY).length).toBe(1);
  });
});

describe('test remove listener', () => {
  it('remove ready listener', () => {
    const callback = () => {};
    DidomiListener.addEventListener(DidomiEventType.ERROR, callback);
    DidomiListener.removeEventListener(DidomiEventType.ERROR, callback);
    expect(DidomiListener.listeners.get(DidomiEventType.ERROR).length).toBe(0);
  });
});

describe('test widget listeners', () => {
  it('add and remove show widget listener', () => {
    const callback = () => {};
    DidomiListener.addEventListener(DidomiEventType.SHOW_WIDGET, callback);
    expect(
      DidomiListener.listeners.get(DidomiEventType.SHOW_WIDGET).length
    ).toBe(1);
    DidomiListener.removeEventListener(DidomiEventType.SHOW_WIDGET, callback);
    expect(
      DidomiListener.listeners.get(DidomiEventType.SHOW_WIDGET).length
    ).toBe(0);
  });

  it('add and remove hide widget listener', () => {
    const callback = () => {};
    DidomiListener.addEventListener(DidomiEventType.HIDE_WIDGET, callback);
    expect(
      DidomiListener.listeners.get(DidomiEventType.HIDE_WIDGET).length
    ).toBe(1);
    DidomiListener.removeEventListener(DidomiEventType.HIDE_WIDGET, callback);
    expect(
      DidomiListener.listeners.get(DidomiEventType.HIDE_WIDGET).length
    ).toBe(0);
  });

  it('add and remove widget switch layer listener', () => {
    const callback = () => {};
    DidomiListener.addEventListener(DidomiEventType.WIDGET_SWITCH_LAYER, callback);
    expect(
      DidomiListener.listeners.get(DidomiEventType.WIDGET_SWITCH_LAYER).length
    ).toBe(1);
    DidomiListener.removeEventListener(DidomiEventType.WIDGET_SWITCH_LAYER, callback);
    expect(
      DidomiListener.listeners.get(DidomiEventType.WIDGET_SWITCH_LAYER).length
    ).toBe(0);
  });

  it('add and remove widget custom action listener', () => {
    const callback = () => {};
    DidomiListener.addEventListener(DidomiEventType.WIDGET_CUSTOM_ACTION, callback);
    expect(
      DidomiListener.listeners.get(DidomiEventType.WIDGET_CUSTOM_ACTION).length
    ).toBe(1);
    DidomiListener.removeEventListener(DidomiEventType.WIDGET_CUSTOM_ACTION, callback);
    expect(
      DidomiListener.listeners.get(DidomiEventType.WIDGET_CUSTOM_ACTION).length
    ).toBe(0);
  });

  it('add and remove widget error listener', () => {
    const callback = () => {};
    DidomiListener.addEventListener(DidomiEventType.WIDGET_ERROR, callback);
    expect(
      DidomiListener.listeners.get(DidomiEventType.WIDGET_ERROR).length
    ).toBe(1);
    DidomiListener.removeEventListener(DidomiEventType.WIDGET_ERROR, callback);
    expect(
      DidomiListener.listeners.get(DidomiEventType.WIDGET_ERROR).length
    ).toBe(0);
  });

  it('registers the widget events with the native event emitter', () => {
    DidomiListener.eventEmitter.addListener = jest.fn();
    DidomiListener.init();
    const registered = (
      DidomiListener.eventEmitter.addListener as jest.Mock
    ).mock.calls.map((call) => call[0]);
    expect(registered).toContain('on_show_widget');
    expect(registered).toContain('on_hide_widget');
    expect(registered).toContain('on_widget_switch_layer');
    expect(registered).toContain('on_widget_custom_action');
    expect(registered).toContain('on_widget_error');
  });
});

describe('test consent UI listeners', () => {
  it.each([
    DidomiEventType.CONSENT_UI_READY,
    DidomiEventType.CONSENT_UI_FINISHED,
  ])('add and remove %s listener', (eventType) => {
    const callback = () => {};
    DidomiListener.addEventListener(eventType, callback);
    expect(DidomiListener.listeners.get(eventType).length).toBe(1);
    DidomiListener.removeEventListener(eventType, callback);
    expect(DidomiListener.listeners.get(eventType).length).toBe(0);
  });

  it('registers the consent UI events with the native event emitter', () => {
    DidomiListener.eventEmitter.addListener = jest.fn();
    DidomiListener.init();
    const registered = (
      DidomiListener.eventEmitter.addListener as jest.Mock
    ).mock.calls.map((call) => call[0]);
    expect(registered).toContain('on_consent_ui_ready');
    expect(registered).toContain('on_consent_ui_finished');
  });
});
