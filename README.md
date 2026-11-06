# solarengine-analysis-react-native

SolarEngine sdk plugin for ReactNative

SolarEngine ReactNative Plugin (https://help.solar-engine.com/en/docs/Quick-Integration-yk3V)

More about SolarEngine: (https://www.solar-engine.com/en)

## Installation

```sh
//Regions outside Mainland China
//npm install solarengine-analysis-react-native

//For Mainland China
//npm install solarengine-analysis-react-native-cn

```

## Usage


```js
import SolarEngine from 'solarengine-analysis-react-native';

let appKey = ""; 
if (Platform.OS === 'ios') {
   appKey = "your_iOS_appkey";//replace with your own appkey
} else if (Platform.OS === 'android') {
   appKey = "your_Android_appkey";//replace with your own appkey
}    
SolarEngine.preInit(appKey);

```


## 初始化前获取 distinct_id（仅 Android）

`getDistinctIdBeforeInit(): string` 用于在**预初始化 `preInit(appKey)` 后、正式初始化 SDK（`initialize` / `initiate`）前**获取 `distinct_id`。

接口无参数，Context 由 Android 桥接层通过 `getReactApplicationContext()` 提供，内部调用原生 `getDistinctIdWithContext(Context)`。同步返回字符串，无需 Promise、`async` 或 `await`。iOS、鸿蒙不支持此接口；在非 Android 平台调用时，JS 层打印不支持提示并返回空字符串，不调用原生方法。

```javascript
import { Platform } from 'react-native';
import * as SolarEngine from 'solarengine-analysis-react-native-cn';

if (Platform.OS === 'android') {
  SolarEngine.preInit('your_Android_appkey');
  const distinctId = SolarEngine.getDistinctIdBeforeInit();
  console.log('distinct_id:', distinctId);
  // 获取完成后，再按正常流程正式初始化 SDK。
}
```

Android SDK 依赖必须包含 `getDistinctIdWithContext(Context)`；本插件默认依赖已升级为 1.3.5。若应用覆盖了 SDK 版本，请确认所用版本包含该方法。

Demo 验证：Android 先预初始化，暂不正式初始化，再点击 `GetDistinctIdBeforeInit`；iOS、鸿蒙也显示此按钮，用于验证不支持平台的返回行为。页面以 JSON 字符串显示结果：Android 返回 `distinct_id`，其他平台应显示 `""`，并打印不支持提示。鸿蒙测试使用 `exampleforharmony` Demo。

## Contributing

See the [contributing guide](CONTRIBUTING.md) to learn how to contribute to the repository and the development workflow.

## License

MIT

---

Made with [create-react-native-library](https://github.com/callstack/react-native-builder-bob)
