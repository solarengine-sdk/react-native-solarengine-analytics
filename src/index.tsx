import SolarengineAnalysis from './NativeSolarengineAnalysisReactNative';
import { Platform } from 'react-native';
import { log } from './Utils';
import {
  ConfigItem,
  stringItem,
  booleanItem,
  numberItem,
  objectItem,
} from './ConfigItem';

export const SolarEnginePluginVersion = '1.7.3';

import type {
  SolarEngineInitiateOptions,
  InitiateCompletionInfo,
  se_initial_config,
  RemoteConfig,
  attribution,
  deeplink,
  deferredDeeplink,
  requestTrackingAuthorizationCompletion,
  DeepLinkInfo,
  DeferredDeepLinkInfo,
  CustomDomain,
} from './se_initial_config';

import {
  RemoteConfigMergeType,
  ATTrackingManagerAuthorizationStatus,
} from './se_initial_config';

import type {
  SEAdImpressionEventAttribute,
  SEAdClickEventAttribute,
  SEIAPEventAttribute,
  SEAppAttrEventAttribute,
  SEOrderEventAttribute,
  SERegisterEventAttribute,
  SELoginEventAttribute,
  SECustomEventAttribute,
} from './pre_defined_event';
import {
  PresetEventType,
  AdType,
  SEIAPStatus,
  decorateEventType,
  SKAdNetworkCoarseType,
  Alipay,
  Weixin,
  ApplePay,
  Paypal,
} from './pre_defined_event';

import type { AttributionInfo } from './types/attribution';

type HarmonyCallbackModule = {
  fetchDistinctId(callback: (result: string) => void): void;
  fetchVisitor(callback: (result: string) => void): void;
  retrievePresetProperties(callback: (result: Object) => void): void;
  currentPlatform(): string;
  authorizationCompleted(): void;
  setInternalLogEnabled(enabled: boolean): void;
  requestPermissionsFromUser(callback: (status: number) => void): void;
};

const HarmonySolarengineAnalysis =
  SolarengineAnalysis as typeof SolarengineAnalysis & HarmonyCallbackModule;

export function multiply(a: number, b: number): number {
  return SolarengineAnalysis.multiply(a, b);
}

/************** SDK Initiate *****************/

export function preInit(appKey: string) {
  SolarengineAnalysis.preInit(appKey);
}

function harmonyPlatform(): boolean {
  if (Platform.OS === 'android' || Platform.OS === 'ios') {
    return false;
  }
  try {
    if (
      HarmonySolarengineAnalysis &&
      typeof HarmonySolarengineAnalysis.currentPlatform === 'function'
    ) {
      return HarmonySolarengineAnalysis.currentPlatform() === 'harmony';
    }
  } catch (e) {
    return false;
  }
  return false;
}
function _setReactNativeBridgeVersion() {
  SolarengineAnalysis.setReactNativeBridgeVersion(SolarEnginePluginVersion);
}

function _handleAttribution(attribution: attribution | undefined) {
  if (attribution === undefined) {
    return;
  }

  // 递归处理归因数据
  function processAttributionData(data: any): Record<string, any> {
    if (!data || typeof data !== 'object') {
      return {};
    }

    const result: Record<string, any> = {};
    for (const [key, value] of Object.entries(data)) {
      if (value === null || value === undefined) {
        continue;
      }

      if (key === 're_data' && typeof value === 'object') {
        // 递归处理 re_data
        result[key] = processAttributionData(value);
      } else {
        result[key] = String(value);
      }
    }

    return result;
  }

  SolarengineAnalysis.registerAttribution((attributionResult: Object) => {
    const dictData = attributionResult as {
      [key: string]:
        | string
        | number
        | any[]
        | { [key: string]: string | number | any[] };
    };

    var reactnative_code = null;
    var reactnative_data = null;

    if (Platform.OS === 'ios') {
      reactnative_code = dictData.reactnative_code;
      reactnative_data = dictData.reactnative_data;
    } else if (Platform.OS === 'android') {
      var android_object_wrapper = dictData.android_object_wrapper_key as {
        [key: string]: string | number | any[];
      };
      reactnative_code = android_object_wrapper.reactnative_code;
      reactnative_data = android_object_wrapper.reactnative_data;
    } else {
      reactnative_code = dictData.reactnative_code;
      reactnative_data = dictData.reactnative_data;
    }

    let code = reactnative_code as number;
    if (code === 0) {
      if (attribution) {
        if (reactnative_data && typeof reactnative_data === 'object') {
          const attributionData = processAttributionData(reactnative_data);
          attribution(code, attributionData as AttributionInfo);
        } else {
          code = -1;
          attribution(code);
        }
      }
    } else {
      if (attribution) {
        attribution(code);
      }
    }
  });
}

function _handleSeparatedAttribution(
  kind: 'UA' | 'RE',
  callback: attribution | undefined
): void {
  if (callback === undefined) {
    return;
  }
  if (
    Platform.OS !== 'ios' &&
    Platform.OS !== 'android' &&
    !harmonyPlatform()
  ) {
    log(`"set${kind}AttributionListener" is not supported on this platform`);
    return;
  }

  const register =
    kind === 'UA'
      ? SolarengineAnalysis.setUAAttributionListener
      : SolarengineAnalysis.setREAttributionListener;

  register((result: Object) => {
    const dictData = result as {
      [key: string]:
        | string
        | number
        | any[]
        | { [key: string]: string | number | any[] };
    };
    const nativeResult =
      Platform.OS === 'android'
        ? (dictData.android_object_wrapper_key as
            | { [key: string]: string | number | any[] }
            | undefined)
        : dictData;
    const code = nativeResult?.reactnative_code;
    const attributionData = nativeResult?.reactnative_data;

    if (typeof code !== 'number') {
      callback(-1);
      return;
    }

    if (code !== 0) {
      callback(code);
      return;
    }

    if (attributionData && typeof attributionData === 'object') {
      callback(code, attributionData as AttributionInfo);
    } else {
      callback(-1);
    }
  });
}

function _handleDeepLink(deeplink: deeplink | undefined) {
  if (deeplink === undefined) {
    return;
  }

  if (Platform.OS === 'ios') {
    return;
  }

  SolarengineAnalysis.registerDeeplink((deeplinkResult: Object) => {
    const dictData = deeplinkResult as {
      [key: string]: string | number | Object;
    };

    var reactnative_code = null;
    var reactnative_data = null;

    if (Platform.OS === 'ios' || harmonyPlatform()) {
      reactnative_code = dictData.reactnative_code;
      reactnative_data = dictData.reactnative_data;
    } else if (Platform.OS === 'android') {
      var android_object_wrapper = dictData.android_object_wrapper_key as {
        [key: string]: string | number | any[];
      };
      reactnative_code = android_object_wrapper.reactnative_code;
      reactnative_data = android_object_wrapper.reactnative_data;
    }

    // if (reactnative_code) //这里如果reactnative_code是0，那么if (reactnative_code)永远是false
    if (reactnative_code !== null && reactnative_code !== undefined) {
      let code = reactnative_code as number;
      if (code === 0) {
        let data = reactnative_data as DeepLinkInfo;
        // as { [key: string]: string | any[] };
        if (deeplink) {
          if (data !== undefined) {
            deeplink(code, data);
          } else {
            deeplink(-2);
          }
        }
      } else {
        if (deeplink) {
          deeplink(code);
        }
      }
    } else {
      if (deeplink) {
        deeplink(-1);
      }
    }
  });
}
function _handleDeferredDeeplink(
  deferredDeeplink: deferredDeeplink | undefined
) {
  if (deferredDeeplink === undefined) {
    return;
  }

  SolarengineAnalysis.registerDeferredDeeplink(
    (deferredDeeplinkResult: Object) => {
      const dictData = deferredDeeplinkResult as {
        [key: string]: string | number | Object;
      };

      var reactnative_code = null;
      var reactnative_data = null;

      if (Platform.OS === 'ios' || harmonyPlatform()) {
        reactnative_code = dictData.reactnative_code;
        reactnative_data = dictData.reactnative_data;
      } else if (Platform.OS === 'android') {
        var android_object_wrapper = dictData.android_object_wrapper_key as {
          [key: string]: string | number | any[];
        };
        reactnative_code = android_object_wrapper.reactnative_code;
        reactnative_data = android_object_wrapper.reactnative_data;
      }
      //if (reactnative_code) {////这里如果reactnative_code是0，那么if (reactnative_code)永远是false
      if (reactnative_code !== null && reactnative_code !== undefined) {
        let code = reactnative_code as number;
        if (code === 0) {
          let data = reactnative_data as DeferredDeepLinkInfo;
          // as { [key: string]: string | any[] };
          if (deferredDeeplink) {
            if (data !== undefined) {
              deferredDeeplink(code, data);
            } else {
              deferredDeeplink(-2);
            }
          }
        } else {
          if (deferredDeeplink) {
            deferredDeeplink(code);
          }
        }
      } else {
        if (deferredDeeplink) {
          deferredDeeplink(-1);
        }
      }
    }
  );
}

function _buildInitiateCompletionInfo(code: number): InitiateCompletionInfo {
  let result: InitiateCompletionInfo = {
    success: false,
    errorCode: undefined,
    message: undefined,
  };
  if (code === 0) {
    result.success = true;
    result.message = 'SDK Initiate Successfully';
  } else {
    result.success = false;
    result.errorCode = code;
    switch (code) {
      case 101:
        result.message = `"initiate()" should be invoked after "preInit()"`;
        break;
      case 102:
        result.message = 'Your appKey is invalid';
        break;
    }
  }
  return result;
}

export function initialize(
  appKey: string,
  options: SolarEngineInitiateOptions,
  completion: (result: InitiateCompletionInfo) => void
) {
  _setReactNativeBridgeVersion();

  _handleAttribution(options.attribution);
  _handleSeparatedAttribution('UA', options.uaAttribution);
  _handleSeparatedAttribution('RE', options.reAttribution);
  _handleDeepLink(options.deeplink);
  _handleDeferredDeeplink(options.deferredDeeplink);

  SolarengineAnalysis.registerInitiateComplete((code: number) => {
    let completionInfo: InitiateCompletionInfo =
      _buildInitiateCompletionInfo(code);
    completion(completionInfo);
  });

  SolarengineAnalysis.initialize(
    appKey,
    options.config || {},
    options.remoteConfig || {},
    options.customDomain || {}
  );
}

/************** Attribution *****************/
/** @deprecated Use getUAAttributionData or getREAttributionData instead. */
export function retrieveAttribution(): AttributionInfo | null {
  if (Platform.OS === 'ios') {
    let result = SolarengineAnalysis.retrieveAttribution();
    if (result == null) {
      return null;
    }
    let data = result as AttributionInfo;
    return data;
  } else if (Platform.OS === 'android') {
    let result = SolarengineAnalysis.retrieveAttribution();
    if (result == null) {
      return null;
    }

    const dictData = result as { [key: string]: Object };
    let resultObject = dictData.android_object_wrapper_key as Object;
    let data = resultObject as AttributionInfo;
    return data;
  }
  return SolarengineAnalysis.retrieveAttribution() as AttributionInfo;
}

export function getUAAttributionData(): AttributionInfo | null {
  if (Platform.OS === 'ios' || Platform.OS === 'android' || harmonyPlatform()) {
    return SolarengineAnalysis.getUAAttributionData() as AttributionInfo | null;
  }
  log('"getUAAttributionData" is not supported on this platform');
  return null;
}

export function getREAttributionData(): AttributionInfo | null {
  if (Platform.OS === 'ios' || Platform.OS === 'android' || harmonyPlatform()) {
    return SolarengineAnalysis.getREAttributionData() as AttributionInfo | null;
  }
  log('"getREAttributionData" is not supported on this platform');
  return null;
}

/************** DistinctId *****************/
/** 仅 Android：在 preInit 后、正式初始化 SDK 前同步获取 distinct_id；其他平台返回空字符串。 */
export function getDistinctIdBeforeInit(): string {
  if (Platform.OS !== 'android') {
    log('"getDistinctIdBeforeInit" is only supported on Android');
    return '';
  }
  return SolarengineAnalysis.getDistinctIdBeforeInit();
}

/** Returns the Android distinct ID, including before SDK initialization after preInit. Returns an empty string if unavailable or on other platforms. */
export function getDistinctIdWithContext(): string {
  return getDistinctIdBeforeInit();
}

export function fetchDistinctId(): string {
  if (harmonyPlatform()) {
    log(
      `"fetchDistinctId" is callback-only on harmony, use "fetchDistinctIdWithCallback"`
    );
    return '';
  }
  let distinctId = SolarengineAnalysis.fetchDistinctId();
  return distinctId;
}
export function fetchDistinctIdWithCallback(
  callback: (str: string) => void
): void {
  if (Platform.OS === 'ios' || Platform.OS === 'android') {
    log(`"fetchDistinctIdWhitCallback" not supported in iOS or Android device`);
  } else {
    HarmonySolarengineAnalysis.fetchDistinctId(callback);
  }
}

/************** VisitorID *****************/
export function setVisitorID(visitorID: string) {
  SolarengineAnalysis.setVisitorID(visitorID);
}

export function fetchVisitor(): string {
  if (harmonyPlatform()) {
    log(
      `"fetchVisitor" is callback-only on harmony, use "fetchVisitorWithCallback"`
    );
    return '';
  }
  let visitor = SolarengineAnalysis.fetchVisitor();
  return visitor;
}
export function fetchVisitorWithCallback(
  callback: (str: string) => void
): void {
  if (Platform.OS === 'ios' || Platform.OS === 'android') {
    log(`"fetchVisitorWithCallback" not supported in iOS or Android device`);
  } else {
    HarmonySolarengineAnalysis.fetchVisitor(callback);
  }
}

/************** AccountID *****************/
export function login(accountID: string) {
  SolarengineAnalysis.login(accountID);
}
export function fetchAccount(): string {
  let accountID = SolarengineAnalysis.fetchAccount();
  return accountID;
}
export function logout() {
  SolarengineAnalysis.logout();
}

/************** SuperProperties *****************/
export function setSuperProperties(superProperties: Object) {
  SolarengineAnalysis.setSuperProperties(superProperties);
}
export function unsetSuperProperty(key: string) {
  SolarengineAnalysis.unsetSuperProperty(key);
}
export function clearSuperProperties() {
  SolarengineAnalysis.clearSuperProperties();
}

/************** Properties for all Preset event *****************/
export function retrievePresetProperties(): Object {
  if (harmonyPlatform()) {
    log(
      `"retrievePresetProperties" is callback-only on harmony, use "retrievePresetPropertiesWithCallBack"`
    );
    return {};
  }
  if (Platform.OS === 'ios') {
    let presetProperties = SolarengineAnalysis.retrievePresetProperties();
    return presetProperties;
  } else if (Platform.OS === 'android') {
    let result = SolarengineAnalysis.retrievePresetProperties();
    if (result == null) return {};

    const dictData = result as { [key: string]: Object };
    let resultObject = dictData.android_object_wrapper_key as Object;
    return resultObject;
  }
  let presetProperties = SolarengineAnalysis.retrievePresetProperties();
  return presetProperties;
}
export function retrievePresetPropertiesWithCallBack(
  callback: (result: Object) => void
): void {
  if (Platform.OS === 'ios' || Platform.OS === 'android') {
    log(
      `"retrievePresetPropertiesWithCallBack" not supported in iOS or Android device`
    );
  } else {
    HarmonySolarengineAnalysis.retrievePresetProperties(callback);
  }
}

/************** Properties for specified Preset event *****************/
export function setPreSetEventWithProperties(
  eventType: PresetEventType,
  properties?: Object
) {
  SolarengineAnalysis.setPresetProperties(String(eventType), properties);
}

/************** Predefined Events *****************/
export function trackAdImpressionWithAttributes(
  adImpressionEventAttribute: SEAdImpressionEventAttribute
) {
  SolarengineAnalysis.trackAdImpressionWithAttributes(
    adImpressionEventAttribute
  );
}
export function trackAdClickWithAttributes(
  adClickEventAttribute: SEAdClickEventAttribute
) {
  SolarengineAnalysis.trackAdClickWithAttributes(adClickEventAttribute);
}
export function trackIAPWithAttributes(iapEventAttribute: SEIAPEventAttribute) {
  SolarengineAnalysis.trackIAPWithAttributes(iapEventAttribute);
}
export function trackAppAttrWithAttributes(
  appAttrEventAttribute: SEAppAttrEventAttribute
) {
  SolarengineAnalysis.trackAppAttrWithAttributes(appAttrEventAttribute);
}
export function trackOrderWithAttributes(
  orderEventAttribute: SEOrderEventAttribute
) {
  SolarengineAnalysis.trackOrderWithAttributes(orderEventAttribute);
}
export function trackRegisterWithAttributes(
  registerEventAttribute: SERegisterEventAttribute
) {
  SolarengineAnalysis.trackRegisterWithAttributes(registerEventAttribute);
}
export function trackLoginWithAttributes(
  loginEventAttribute: SELoginEventAttribute
) {
  SolarengineAnalysis.trackLoginWithAttributes(loginEventAttribute);
}

/************** Custom Event *****************/
export function trackCustomEvent(
  eventName: string,
  customProperties?: Object,
  preProperties?: Object,
  eventAlias?: string
) {
  SolarengineAnalysis.trackCustomEvent(
    eventName,
    customProperties,
    preProperties,
    eventAlias
  );
}

/************** Duration Event *****************/
export function eventStart(eventName: string) {
  SolarengineAnalysis.eventStart(eventName);
}
export function eventEnd(
  eventName: string,
  properties?: Object,
  eventAlias?: string
) {
  SolarengineAnalysis.eventEnd(eventName, properties, eventAlias);
}
/************** First-Time Event *****************/
export function trackFirstEvent(
  firstCheckId: string,
  eventAttribute: SERegisterEventAttribute | SECustomEventAttribute
) {
  let _eventAttribute = decorateEventType(eventAttribute);
  SolarengineAnalysis.trackFirstEvent(firstCheckId, _eventAttribute);
}
/************** Set User Property *****************/
export function userPropertiesInit(properties: Object) {
  SolarengineAnalysis.userPropertiesInit(properties);
}
export function userPropertiesUpdate(properties: Object) {
  SolarengineAnalysis.userPropertiesUpdate(properties);
}
export function userPropertiesAdd(properties: Map<string, number>) {
  const obj: Record<string, number> = {};
  for (const [key, value] of properties) {
    obj[key] = value;
  }
  SolarengineAnalysis.userPropertiesAdd(obj);
}
export function userPropertiesUnset(keys: Array<string>) {
  SolarengineAnalysis.userPropertiesUnset(keys);
}
export function userPropertiesAppend(properties: Object) {
  SolarengineAnalysis.userPropertiesAppend(properties);
}

export enum SEUserDeleteType {
  ByAccountId = 1,
  ByVisitorId = 2,
}
export function userPropertiesDelete(deleteType: SEUserDeleteType) {
  SolarengineAnalysis.userPropertiesDelete(deleteType);
}

/************** Report Event Immediately *****************/
export function reportEventimmediately() {
  SolarengineAnalysis.reportEventimmediately();
}

/************** Deep Linking *****************/
export function trackAppReEngagement(customProperties: Object) {
  SolarengineAnalysis.trackAppReEngagement(customProperties);
}
export function appDeeplinkOpenURL(urlString: string) {
  SolarengineAnalysis.appDeeplinkOpenURL(urlString);
}
/************** Deferred Deep Linking *****************/
/************** Connect Native App & H5 *****************/

/************** RemoteConfig *****************/
export function setDefaultConfig(configs: Array<ConfigItem>) {
  let _configs: Object[] = [];
  for (let _config of configs) {
    let config = _config as ConfigItem;
    let name = config.name;
    let value = config.value;
    let type: number = config.type;

    let obj = { name, value: value, type: type };
    _configs.push(obj);
  }
  if (_configs.length === 0) {
    log('The default config that you passed is empty');
    return;
  }

  SolarengineAnalysis.setDefaultConfig(_configs);
}
export function setRemoteConfigEventProperties(properties: Object) {
  SolarengineAnalysis.setRemoteConfigEventProperties(properties);
}
export function setRemoteConfigUserProperties(properties: Object) {
  SolarengineAnalysis.setRemoteConfigUserProperties(properties);
}

export function fastFetchRemoteConfigWithKey(
  key: string,
  completion: (value: object | null) => void
) {
  SolarengineAnalysis.fastFetchRemoteConfigWithKey(key, (value?: object) => {
    if (value) {
      completion(value);
    } else {
      completion(null);
    }
  });
}
export function fastFetchRemoteConfig(
  completion: (configs: Object | null) => void
) {
  SolarengineAnalysis.fastFetchRemoteConfig((configs?: Object) => {
    if (completion) {
      if (configs) {
        completion(configs);
      } else {
        completion(null);
      }
    }
  });
}
export function asyncFetchRemoteConfigWithKey(
  key: string,
  completion: (value: object | null) => void
) {
  SolarengineAnalysis.asyncFetchRemoteConfigWithKey(key, (value?: object) => {
    if (value) {
      completion(value);
    } else {
      completion(null);
    }
  });
}
export function asyncFetchRemoteConfig(
  completion: (configs: Object | null) => void
) {
  SolarengineAnalysis.asyncFetchRemoteConfig((configs?: Object) => {
    if (completion) {
      if (configs) {
        completion(configs);
      } else {
        completion(null);
      }
    }
  });
}
/************** GDPR *****************/
export function setGDPRArea(isGDPRArea: boolean) {
  if (harmonyPlatform()) {
    log(`"setGDPRArea" not supported in harmony device`);
  } else {
    SolarengineAnalysis.setGDPRArea(isGDPRArea);
  }
}

/************** iOS *****************/
/************** ATT Authorization *****************/

export function requestTrackingAuthorization(
  completion?: requestTrackingAuthorizationCompletion
) {
  if (Platform.OS === 'ios') {
    SolarengineAnalysis.requestTrackingAuthorization(
      (status: ATTrackingManagerAuthorizationStatus) => {
        if (completion) {
          completion(status);
        }
      }
    );
  } else if (Platform.OS === 'android') {
    log(`"requestTrackingAuthorization" not supported in Android OS device`);
  } else if (harmonyPlatform()) {
    log(`"requestTrackingAuthorization" not supported in harmony device`);
  }
}

/************** SKAdNetwork *****************/

/* eslint-disable no-bitwise */
export function updatePostbackConversionValue(
  conversionValue: number,
  coarseValue?: SKAdNetworkCoarseType,
  lockWindow?: Boolean
): Promise<Object | null> {
  if (Platform.OS === 'ios') {
    return new Promise((resolve) => {
      let completionHandler = (error: Object) => {
        if (error) {
          resolve(error);
        } else {
          resolve(null);
        }
      };
      let _type: number = 0;
      let _conversionValue: number = conversionValue;
      if (_conversionValue) {
        _type = 1;
      }
      let _coarseValue: string = '';
      if (coarseValue != null) {
        _type = _type | 2;
        _coarseValue = coarseValue;
      }
      let _lockWindow: boolean = false;
      if (lockWindow != null) {
        _type = _type | 4;
        _lockWindow = Boolean(lockWindow);
      }

      SolarengineAnalysis.updatePostbackConversionValue(
        _type,
        _conversionValue,
        _coarseValue,
        _lockWindow,
        completionHandler
      );
    });
  } else if (Platform.OS === 'android') {
    log(`"updatePostbackConversionValue" not supported in Android OS device`);
    return Promise.resolve(null);
  } else if (harmonyPlatform()) {
    log(`"updatePostbackConversionValue" not supported in harmony device`);
    return Promise.resolve(null);
  }
  return Promise.reject(new Error('Unsupported platform'));
}

/************** Android *****************/
export function setOaid(oaid?: string) {
  if (Platform.OS === 'ios') {
    log(`"setOaid" not supported in iOS device`);
  } else {
    SolarengineAnalysis.setOaid(oaid);
  }
}
export function setGaid(gaid: string) {
  if (Platform.OS === 'ios' || harmonyPlatform()) {
    log(`"setGaid" not supported in iOS or harmony device`);
  } else {
    SolarengineAnalysis.setGaid(gaid);
  }
}
export function setChannel(channel: string) {
  if (Platform.OS !== 'android') {
    log(`"setChannel" not supported in iOS or harmony device`);
  } else {
    SolarengineAnalysis.setChannel(channel);
  }
}
export function authorizationCompleted() {
  if (harmonyPlatform()) HarmonySolarengineAnalysis.authorizationCompleted();
  else log(`"authorizationCompleted" not supported in iOS  or Android device`);
}
export function setInternalLogEnabled(enabled: boolean) {
  if (harmonyPlatform())
    HarmonySolarengineAnalysis.setInternalLogEnabled(enabled);
  else log(`"setInternalLogEnabled" not supported in iOS or Android device`);
}
export function requestPermissionsFromUser(callback: (status: number) => void) {
  if (harmonyPlatform())
    HarmonySolarengineAnalysis.requestPermissionsFromUser(callback);
  else
    log(`"requestPermissionsFromUser" not supported in iOS  or Android device`);
}

export type {
  se_initial_config,
  RemoteConfig,
  deeplink,
  deferredDeeplink,
  attribution,
  requestTrackingAuthorizationCompletion,
  SolarEngineInitiateOptions,
  InitiateCompletionInfo,
  DeepLinkInfo,
  DeferredDeepLinkInfo,
  CustomDomain,
  SEAdImpressionEventAttribute,
  SEAdClickEventAttribute,
  SEIAPEventAttribute,
  SEAppAttrEventAttribute,
  SEOrderEventAttribute,
  SERegisterEventAttribute,
  SELoginEventAttribute,
  SECustomEventAttribute,
  AttributionInfo,
};

export {
  RemoteConfigMergeType,
  ATTrackingManagerAuthorizationStatus,
  PresetEventType,
  AdType,
  SEIAPStatus,
  SKAdNetworkCoarseType,
  Alipay,
  Weixin,
  ApplePay,
  Paypal,
  ConfigItem,
  stringItem,
  booleanItem,
  numberItem,
  objectItem,
};
