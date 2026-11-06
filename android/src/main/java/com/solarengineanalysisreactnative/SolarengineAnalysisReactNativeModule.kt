package com.solarengineanalysisreactnative


import android.net.Uri
import android.util.Log
import com.facebook.react.bridge.Arguments
import com.facebook.react.bridge.Callback
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactMethod
import com.facebook.react.bridge.ReadableArray
import com.facebook.react.bridge.ReadableMap
import com.facebook.react.bridge.WritableMap
import com.facebook.react.module.annotations.ReactModule
import com.reyun.solar.engine.DeferredDeepLinkCallback
import com.reyun.solar.engine.OnAttributionListener
import com.reyun.solar.engine.SeSdkSource
import com.reyun.solar.engine.SolarEngineConfig
import com.reyun.solar.engine.SolarEngineManager
import com.reyun.solar.engine.config.CustomDomain
import com.reyun.solar.engine.config.RemoteConfig
import com.reyun.solar.engine.infos.PresetEventType
import com.reyun.solar.engine.infos.SEAdClickEventModel
import com.reyun.solar.engine.infos.SEAdImpEventModel
import com.reyun.solar.engine.infos.SEAppReEngagementModel
import com.reyun.solar.engine.infos.SEAttrEventModel
import com.reyun.solar.engine.infos.SEBaseFirstEventModel
import com.reyun.solar.engine.infos.SECustomEventModel
import com.reyun.solar.engine.infos.SELoginEventModel
import com.reyun.solar.engine.infos.SEOrderEventModel
import com.reyun.solar.engine.infos.SEPurchaseEventModel
import com.reyun.solar.engine.infos.SERegisterEventModel
import com.reyun.solar.engine.remoteconfig.OnRemoteConfigReceivedData
import com.reyun.solar.engine.remoteconfig.OnRemoteConfigReceivedGenericsData
import com.reyun.solar.engine.remoteconfig.RemoteConfigManager
import com.reyun.solar.engine.tracker.SEUserDeleteType
import org.json.JSONArray
import org.json.JSONObject

@ReactModule(name = SolarengineAnalysisReactNativeModule.NAME)
class SolarengineAnalysisReactNativeModule(reactContext: ReactApplicationContext) :
  NativeSolarengineAnalysisReactNativeSpec(reactContext) {

  override fun getName(): String {
    return NAME
  }

  // Example method
  // See https://reactnative.dev/docs/native-modules-android
  override fun multiply(a: Double, b: Double): Double {
    return a * b
  }

  companion object {
    const val NAME = "SolarengineAnalysisReactNative"
    var isLoggingEnabled: Boolean = false

  }


  private fun log(obj: Any, method: String) {

//    if (!isLoggingEnabled){
//      return
//    }
    if (obj is String){
      var content:String = obj.toString()
      if (content.isEmpty()){
        Log.d("[SolarEngine Android Bridge]",
          "Method: $method invoked"
        )
      }else{
        Log.d("[SolarEngine Android Bridge]",
          "Method: $method invoked \nLogContent:  $content"
        )
      }

    }else{
      Log.d("[SolarEngine Android Bridge]",
        "Method: $method invoked \n Log Content:  $obj"
      )
    }
  }
  private fun error(obj: Any, method: String) {

    if (obj is String){
      var content:String = obj.toString()
      if (content.isEmpty()){
        content = "\"log content is empty\""
      }
      Log.e("[SolarEngine Android Bridge]",
        "Method: $method invoked \nLogContent:  $content"
      )
    }else{
      Log.e("[SolarEngine Android Bridge]",
        "Method: $method invoked \n Log Content:  $obj"
      )
    }
  }

  private fun setAttributionCallback(callback: Callback) {
    val singleton = SolarEngineSingleton.getInstance()
    synchronized(singleton) {
      singleton.attribution = callback
    }
  }

  private fun takeAttributionCallback(): Callback? {
    val singleton = SolarEngineSingleton.getInstance()
    return synchronized(singleton) {
      val callback = singleton.attribution
      singleton.attribution = null
      callback
    }
  }

  private fun setUAAttributionCallback(callback: Callback) {
    val singleton = SolarEngineSingleton.getInstance()
    synchronized(singleton) {
      singleton.uaAttribution = callback
    }
  }

  private fun getUAAttributionCallback(): Callback? {
    val singleton = SolarEngineSingleton.getInstance()
    return synchronized(singleton) { singleton.uaAttribution }
  }

  private fun takeUAAttributionCallback(): Callback? {
    val singleton = SolarEngineSingleton.getInstance()
    return synchronized(singleton) {
      val callback = singleton.uaAttribution
      singleton.uaAttribution = null
      callback
    }
  }

  private fun setREAttributionCallback(callback: Callback) {
    val singleton = SolarEngineSingleton.getInstance()
    synchronized(singleton) {
      singleton.reAttribution = callback
    }
  }

  private fun getREAttributionCallback(): Callback? {
    val singleton = SolarEngineSingleton.getInstance()
    return synchronized(singleton) { singleton.reAttribution }
  }

  private fun takeREAttributionCallback(): Callback? {
    val singleton = SolarEngineSingleton.getInstance()
    return synchronized(singleton) {
      val callback = singleton.reAttribution
      singleton.reAttribution = null
      callback
    }
  }

  private fun setDeeplinkCallback(callback: Callback) {
    val singleton = SolarEngineSingleton.getInstance()
    synchronized(singleton) {
      singleton.deeplink = callback
    }
  }

  private fun takeDeeplinkCallback(): Callback? {
    val singleton = SolarEngineSingleton.getInstance()
    return synchronized(singleton) {
      val callback = singleton.deeplink
      singleton.deeplink = null
      callback
    }
  }

  private fun setDeferredDeeplinkCallback(callback: Callback) {
    val singleton = SolarEngineSingleton.getInstance()
    synchronized(singleton) {
      singleton.deferredDeeplink = callback
    }
  }

  private fun takeDeferredDeeplinkCallback(): Callback? {
    val singleton = SolarEngineSingleton.getInstance()
    return synchronized(singleton) {
      val callback = singleton.deferredDeeplink
      singleton.deferredDeeplink = null
      callback
    }
  }

  private fun setInitiateCompleteCallback(callback: Callback) {
    val singleton = SolarEngineSingleton.getInstance()
    synchronized(singleton) {
      singleton.initiateComplete = callback
    }
  }

  private fun takeInitiateCompleteCallback(): Callback? {
    val singleton = SolarEngineSingleton.getInstance()
    return synchronized(singleton) {
      val callback = singleton.initiateComplete
      singleton.initiateComplete = null
      callback
    }
  }

  private fun remoteConfigDisabledMessage(apiName: String): String {
    return "RemoteConfig is disabled. Enable SolarengineAnalysisGradleProperties_EnableRemoteConfig=true before calling $apiName."
  }


  @ReactMethod
  override fun setReactNativeBridgeVersion(pluginVersion: String) {
    val log = "pluginVersion: $pluginVersion"
    log(log,"setReactNativeBridgeVersion")
    val seSdkSource = SeSdkSource()
    seSdkSource.setSdkType("reactnative")
    seSdkSource.setSubLibVersion(pluginVersion)
    SolarEngineManager.getInstance().setSeSdkSource(seSdkSource)

  }

  @ReactMethod
  override fun preInit(appKey: String) {

    if (appKey.isEmpty()) {
      val message = "appKey can`t be empty"
      error(message, "preInit")
      val myException = RuntimeException("Invalid Params: $message")
      throw myException
    }
    val log = "appKey: $appKey"
    log(log,"preInit")
    val context = reactApplicationContext
    SolarEngineManager.getInstance().preInit(context, appKey)
  }
  @ReactMethod
  override fun registerAttribution(attribution: Callback) {

    log("","registerAttribution")
    setAttributionCallback(attribution)
  }

  @ReactMethod
  override fun setUAAttributionListener(callback: Callback) {
    log("", "setUAAttributionListener")
    setUAAttributionCallback(callback)
  }

  @ReactMethod
  override fun setREAttributionListener(callback: Callback) {
    log("", "setREAttributionListener")
    setREAttributionCallback(callback)
  }

  @ReactMethod
  override fun registerDeeplink(deeplink: Callback) {
    log("","registerDeeplink")

    setDeeplinkCallback(deeplink)
    SolarEngineManager.getInstance().setDeepLinkCallback { code, deeplinkInfo ->

      log("code: $code","setDeepLinkCallback")
      val deeplinkCallback = takeDeeplinkCallback()
      if (deeplinkCallback != null){
        // convert to JS object
        val readableMap = Arguments.createMap()
        val readableValueMap = Arguments.createMap()

        readableValueMap.putInt("reactnative_code", code)
        if (code == 0) {
          //处理deeplink回调成功逻辑
          val innerReadableValueMap = Arguments.createMap()
          innerReadableValueMap.putString("sedpLink",deeplinkInfo.sedpLink)
          innerReadableValueMap.putString("turlId",deeplinkInfo.turlId)
          innerReadableValueMap.putString("from",deeplinkInfo.from)

          val jsonData = SolarEngineRNUtils.mapToJSONObject(deeplinkInfo.customParams)
          val reactnativeData = SolarEngineRNUtils.convertJsonToMap(jsonData)

          innerReadableValueMap.putMap("customParams",reactnativeData.copy())

          readableValueMap.putMap("reactnative_data",innerReadableValueMap.copy())
        }

        readableMap.putMap("android_object_wrapper_key", readableValueMap)

        deeplinkCallback.invoke(readableMap)
      }else{
        log("deeplink callback is null","setDeepLinkCallback")
      }
    }
  }
  @ReactMethod
  override fun registerDeferredDeeplink(deferredDeeplink: Callback) {
    log("","registerDeferredDeeplink")

    setDeferredDeeplinkCallback(deferredDeeplink)

    SolarEngineManager.getInstance().setDeferredDeepLinkCallback(object: DeferredDeepLinkCallback {
      override fun onReceivedSuccess(result: JSONObject) {
        //回调成功
        log("result: $result","onReceivedSuccess")
        val deferredDeeplinkCallback = takeDeferredDeeplinkCallback()
        if (deferredDeeplinkCallback != null){
          // convert to JS object
          val readableMap = Arguments.createMap()
          val readableValueMap = Arguments.createMap()
          readableValueMap.putInt("reactnative_code", 0)
          val reactnativeData = SolarEngineRNUtils.convertJsonToMap(result)
          readableValueMap.putMap("reactnative_data",reactnativeData.copy())

          readableMap.putMap("android_object_wrapper_key", readableValueMap)

          deferredDeeplinkCallback.invoke(readableMap)
        }else{
          log("deferred deeplink callback is null","onReceivedSuccess")
        }
      }

      override fun onReceivedFailed(errorCode: Int) {
        //回调失败
        error("errorCode: $errorCode","onReceivedFailed")

        // convert to JS object
        val deferredDeeplinkCallback = takeDeferredDeeplinkCallback()
        if (deferredDeeplinkCallback != null){
          val readableMap = Arguments.createMap()
          val readableValueMap = Arguments.createMap()
          readableValueMap.putInt("reactnative_code", errorCode)
          readableMap.putMap("android_object_wrapper_key", readableValueMap)
          deferredDeeplinkCallback.invoke(readableMap)
        }else{
          log("deferred deeplink callback is null","onReceivedFailed")
        }

      }
    })
  }
  @ReactMethod
  override fun registerInitiateComplete(initiateComplete: Callback) {
    log("","registerInitiateComplete")

    setInitiateCompleteCallback(initiateComplete)
  }
  @ReactMethod
  override fun initialize(
    appKey: String,
    configMap: ReadableMap?,
    remoteConfigMap: ReadableMap?,
    customDomainMap: ReadableMap?
  ) {

    log(
      "appKey: $appKey, configMap: $configMap, remoteConfigMap: $remoteConfigMap, customDomainMap: $customDomainMap",
      "initialize"
    )
    log("", "initialization beign====")

    if (appKey.isEmpty()) {
      val message = "appKey can`t be empty"
      error(message, "initialize")
      val myException = RuntimeException("Invalid Params: $message")
      throw myException
    }

    val context = reactApplicationContext

    val seConfig = SolarEngineConfig.Builder()

    val androidConfigs = configMap?.getMap("android")

    if (androidConfigs?.hasKey("metaAppId") == true) {
      val metaAppId = androidConfigs.getString("metaAppId")
      seConfig.setFbAppID(metaAppId)
    }
    if (androidConfigs?.hasKey("enablePersonalizedAd") == true) {
      val enablePersonalizedAd = androidConfigs.getBoolean("enablePersonalizedAd")
      seConfig.adPersonalizationEnabled(enablePersonalizedAd)
    }
    if (androidConfigs?.hasKey("enableUserData") == true) {
      val enableUserData = androidConfigs.getBoolean("enableUserData")
      seConfig.adUserDataEnabled(enableUserData)
    }
    if (configMap?.hasKey("enableOAID") == true) {
      seConfig.isOAIDEnabled(configMap.getBoolean("enableOAID"))
    }
    if (androidConfigs?.hasKey("isImeiEnabled") == true) {
      seConfig.isImeiEnabled(androidConfigs.getBoolean("isImeiEnabled"))
    }
    if (androidConfigs?.hasKey("isAndroidIDEnabled") == true) {
      seConfig.isAndroidIDEnabled(androidConfigs.getBoolean("isAndroidIDEnabled"))
    }
    if (androidConfigs?.hasKey("supportMultiProcess") == true) {
      seConfig.supportMultiProcess(androidConfigs.getBoolean("supportMultiProcess"))
    }
    if (androidConfigs?.hasKey("withDisableOAIDRetry") == true) {
      seConfig.withDisableOAIDRetry(androidConfigs.getBoolean("withDisableOAIDRetry"))
    }
    if (androidConfigs?.hasKey("withDisableGAIDRetry") == true) {
      seConfig.witDisableGAIDRetry(androidConfigs.getBoolean("withDisableGAIDRetry")) // SDK typo: witDisableGAIDRetry (missing 'h')
    }
    /*
    ts model keys:
      enable: boolean;
      receiverDomain: string;
      ruleDomain?:string;
      receiverTcpHost?:string;
      ruleTcpHost?:string;
      gatewayTcpHost?:string;
    */
    if (customDomainMap?.hasKey("enabled") == true) {

      val customDomain = CustomDomain()
      customDomain.enable = true // 开启私有化部署
      if(customDomainMap.hasKey("receiverDomain")){
        val receiverDomain = customDomainMap.getString("receiverDomain")
        customDomain.receiverDomain = receiverDomain
      }
      if(customDomainMap.hasKey("ruleDomain")){
        val ruleDomain = customDomainMap.getString("ruleDomain")
        customDomain.ruleDomain = ruleDomain
      }
      if(customDomainMap.hasKey("receiverTcpHost")){
        val receiverTcpHost = customDomainMap.getString("receiverTcpHost")
        customDomain.tcpReceiverHost = receiverTcpHost
      }
      if(customDomainMap.hasKey("ruleTcpHost")){
        val ruleTcpHost = customDomainMap.getString("ruleTcpHost")
        customDomain.tcpRuleHost = ruleTcpHost
      }
      if(customDomainMap.hasKey("gatewayTcpHost")){
        val gatewayTcpHost = customDomainMap.getString("gatewayTcpHost")
        customDomain.tcpGatewayHost = gatewayTcpHost
      }
      seConfig.withCustomDomain(customDomain)
    }

    if (remoteConfigMap?.hasKey("enabled") == true) {
      val remote = RemoteConfig()
      val enabled = remoteConfigMap.getBoolean("enabled")
      remote.setEnable(enabled)

      var mergeType: RemoteConfig.MergeType = RemoteConfig.MergeType.WITH_CACHE
      if (remoteConfigMap.hasKey("mergeType")) {
        val type = remoteConfigMap.getInt("mergeType")
        when (type) {
          1 -> mergeType = RemoteConfig.MergeType.WITH_USER
          2 -> mergeType = RemoteConfig.MergeType.WITH_CACHE
          else -> log("mergeType is invalid", "initialize")
        }
      }
      remote.setMergeType(mergeType)

      val customIDProperties = remoteConfigMap.getMap("customIDProperties")
      if (customIDProperties is ReadableMap && !remoteConfigMap.isNull("customIDProperties")) {
        val jObject = SolarEngineRNUtils.convertMapToJson(customIDProperties)
        remote.setCustomIDProperties(jObject)
      } else {
        error("customIDProperties is invalid", "initialize")
      }

      val customIDEventProperties = remoteConfigMap.getMap("customIDEventProperties")
      if (customIDEventProperties is ReadableMap && !remoteConfigMap.isNull
          ("customIDEventProperties")
      ) {
        val jObject = SolarEngineRNUtils.convertMapToJson(customIDEventProperties)
        remote.setCustomIDEventProperties(jObject)
      } else {
        error("customIDEventProperties is invalid", "initialize")
      }

      val customIDUserProperties = remoteConfigMap.getMap("customIDUserProperties")
      if (customIDUserProperties is ReadableMap && !remoteConfigMap.isNull
          ("customIDUserProperties")
      ) {
        val jObject = SolarEngineRNUtils.convertMapToJson(customIDUserProperties)
        remote.setCustomIDUserProperties(jObject)
      } else {
        error("customIDUserProperties is invalid", "initialize")
      }
      seConfig.withRemoteConfig(remote)
    }

    if (configMap?.hasKey("enableLog") == true) {
      val enableLog = configMap.getBoolean("enableLog")
      if (enableLog) {
        seConfig.logEnabled()
        isLoggingEnabled = true
      }
    }

    if (configMap?.hasKey("enable2G") == true) {
      val enable2G = configMap.getBoolean("enable2G")
      seConfig.enable2GReporting(enable2G)
    }

    if (configMap?.hasKey("enableDebug") == true) {
      val enableDebug = configMap.getBoolean("enableDebug")
      seConfig.isDebugModel(enableDebug)
    }

    if (configMap?.hasKey("enableGDPR") == true) {
      val enableGDPR = configMap.getBoolean("enableGDPR")
      seConfig.isGDPRArea(enableGDPR)
    }

    if (configMap?.hasKey("enableCoppa") == true) {
      val enableCoppa = configMap.getBoolean("enableCoppa")
      seConfig.setCoppaEnabled(enableCoppa)
    }

    if (configMap?.hasKey("enableKidsApp") == true) {
      val enableKidsApp = configMap.getBoolean("enableKidsApp")
      seConfig.setKidsAppEnabled(enableKidsApp)
    }

    if (configMap?.hasKey("enableDeferredDeeplink") == true) {
      val enableDeferredDeeplink = configMap.getBoolean("enableDeferredDeeplink")
      seConfig.enableDeferredDeeplink = enableDeferredDeeplink
    }

    // Core switches (1.3.2+)
    if (configMap?.hasKey("enableAttribution") == true) {
      seConfig.enableAttribution(configMap.getBoolean("enableAttribution"))
    }
    // Core switches (1.3.4+)
    if (configMap?.hasKey("enableSeparatedAttribution") == true) {
      seConfig.enableSeparatedAttribution(configMap.getBoolean("enableSeparatedAttribution"))
    }
    if (configMap?.hasKey("enableAnalytics") == true) {
      seConfig.enableAnalytics(configMap.getBoolean("enableAnalytics"))
    }

    // Data collection switches (1.3.2+, default true)
    if (configMap?.hasKey("enableLanguage") == true) {
      seConfig.enableLanguage(configMap.getBoolean("enableLanguage"))
    }
    if (configMap?.hasKey("enableLocale") == true) {
      seConfig.enableLocale(configMap.getBoolean("enableLocale"))
    }
    if (configMap?.hasKey("enableTimeZone") == true) {
      seConfig.enableTimeZone(configMap.getBoolean("enableTimeZone"))
    }
    if (configMap?.hasKey("enableScreenWH") == true) {
      seConfig.enableScreenWH(configMap.getBoolean("enableScreenWH"))
    }
    if (configMap?.hasKey("enableDensity") == true) {
      seConfig.enableDensity(configMap.getBoolean("enableDensity"))
    }
    if (configMap?.hasKey("enableNetworkType") == true) {
      seConfig.enableNetworkType(configMap.getBoolean("enableNetworkType"))
    }
    if (configMap?.hasKey("enableUA") == true) {
      seConfig.enableUA(configMap.getBoolean("enableUA"))
    }
    if (configMap?.hasKey("enableIPV6") == true) {
      seConfig.enableIPV6Address(configMap.getBoolean("enableIPV6"))
    }
    // enableODID / enableAAID are Harmony-only; Android 1.3.2 SolarEngineConfig.Builder has no such methods.
    val solarEngineConfig:SolarEngineConfig = seConfig.build()
    if (getUAAttributionCallback() != null) {
      solarEngineConfig.setUAAttributionListener(object : OnAttributionListener {
      override fun onAttributionSuccess(attribution: JSONObject) {
        log("attribution: $attribution", "onUAAttributionSuccess")
        val callback = takeUAAttributionCallback()
        if (callback == null) {
          log("UA attribution callback is null or already delivered", "onUAAttributionSuccess")
          return
        }
        val readableMap = Arguments.createMap()
        val readableValueMap = Arguments.createMap()
        readableValueMap.putInt("reactnative_code", 0)
        try {
          readableValueMap.putMap(
            "reactnative_data",
            SolarEngineRNUtils.convertJsonToMap(attribution)
          )
        } catch (e: Exception) {
          error("failed to convert UA attribution: ${e.message}", "onUAAttributionSuccess")
          readableValueMap.putInt("reactnative_code", -1)
        }
        readableMap.putMap("android_object_wrapper_key", readableValueMap)
        callback.invoke(readableMap)
      }

      override fun onAttributionFail(errorCode: Int) {
        error("errorCode: $errorCode", "onUAAttributionFail")
        val callback = takeUAAttributionCallback()
        if (callback == null) {
          log("UA attribution callback is null or already delivered", "onUAAttributionFail")
          return
        }
        val readableMap = Arguments.createMap()
        val readableValueMap = Arguments.createMap()
        readableValueMap.putInt("reactnative_code", errorCode)
        readableMap.putMap("android_object_wrapper_key", readableValueMap)
        callback.invoke(readableMap)
      }
      })
    }
    if (getREAttributionCallback() != null) {
      solarEngineConfig.setREAttributionListener(object : OnAttributionListener {
      override fun onAttributionSuccess(attribution: JSONObject) {
        log("attribution: $attribution", "onREAttributionSuccess")
        val callback = takeREAttributionCallback()
        if (callback == null) {
          log("RE attribution callback is null or already delivered", "onREAttributionSuccess")
          return
        }
        val readableMap = Arguments.createMap()
        val readableValueMap = Arguments.createMap()
        readableValueMap.putInt("reactnative_code", 0)
        try {
          readableValueMap.putMap(
            "reactnative_data",
            SolarEngineRNUtils.convertJsonToMap(attribution)
          )
        } catch (e: Exception) {
          error("failed to convert RE attribution: ${e.message}", "onREAttributionSuccess")
          readableValueMap.putInt("reactnative_code", -1)
        }
        readableMap.putMap("android_object_wrapper_key", readableValueMap)
        callback.invoke(readableMap)
      }

      override fun onAttributionFail(errorCode: Int) {
        error("errorCode: $errorCode", "onREAttributionFail")
        val callback = takeREAttributionCallback()
        if (callback == null) {
          log("RE attribution callback is null or already delivered", "onREAttributionFail")
          return
        }
        val readableMap = Arguments.createMap()
        val readableValueMap = Arguments.createMap()
        readableValueMap.putInt("reactnative_code", errorCode)
        readableMap.putMap("android_object_wrapper_key", readableValueMap)
        callback.invoke(readableMap)
      }
      })
    }
    solarEngineConfig.setOnAttributionListener(object : OnAttributionListener {
      override fun onAttributionSuccess(attribution: JSONObject) {
        //获取归因结果成功时执行的动作
        log("attribution: $attribution","onAttributionSuccess")
        val attributionCallback = takeAttributionCallback()
        if (attributionCallback != null){

          // convert to JS object
          val readableMap = Arguments.createMap()
          val readableValueMap = Arguments.createMap()
          readableValueMap.putInt("reactnative_code", 0)
          val reactnativeData = SolarEngineRNUtils.convertJsonToMap(attribution)
          readableValueMap.putMap("reactnative_data",reactnativeData.copy())

          readableMap.putMap("android_object_wrapper_key", readableValueMap)

          attributionCallback.invoke(readableMap)
        }else{
          log("attribution callback is null","onAttributionSuccess")
        }
      }

      override fun onAttributionFail(errorCode: Int) {
        //获取归因结果失败时执行的动作
        error("errorCode: $errorCode","onAttributionFail")

        val attributionCallback = takeAttributionCallback()
        if (attributionCallback != null){

          log("attribution callback not null","onAttributionFail")

          // convert to JS object
          val readableMap = Arguments.createMap()
          val readableValueMap = Arguments.createMap()
          readableValueMap.putInt("reactnative_code", errorCode)

          readableMap.putMap("android_object_wrapper_key", readableValueMap)

          attributionCallback.invoke(readableMap)
        }else{
          log("attribution callback is null","onAttributionFail")
        }
      }
    })


    SolarEngineManager.getInstance().initialize(
      context, appKey, solarEngineConfig
    ) { code ->
//0: success
      takeInitiateCompleteCallback()?.invoke(code)

      val log = "init code: $code"
      log(log, "OnInitializationCallback")
    }
      log("", "initialization end====")

  }
  /************** Attribution *****************/
  @ReactMethod(isBlockingSynchronousMethod = true)
  override fun retrieveAttribution() :WritableMap?{
    val attribution = SolarEngineManager.getInstance().attribution
    log("attribution: $attribution","retrieveAttribution")

    if (attribution == null){
      return null
    }
    // convert to JS object
    val readableMap = Arguments.createMap()
    val reactnativeData = SolarEngineRNUtils.convertJsonToMap(attribution)

    readableMap.putMap("android_object_wrapper_key", reactnativeData)
    return readableMap
  }

  @ReactMethod(isBlockingSynchronousMethod = true)
  override fun getUAAttributionData(): WritableMap? {
    return try {
      val attribution = SolarEngineManager.getInstance().getUAAttributionData()
      log("attribution: $attribution", "getUAAttributionData")
      attribution?.let { SolarEngineRNUtils.convertJsonToMap(it) }
    } catch (e: Exception) {
      error("failed to get UA attribution: ${e.message}", "getUAAttributionData")
      null
    }
  }

  @ReactMethod(isBlockingSynchronousMethod = true)
  override fun getREAttributionData(): WritableMap? {
    return try {
      val attribution = SolarEngineManager.getInstance().getREAttributionData()
      log("attribution: $attribution", "getREAttributionData")
      attribution?.let { SolarEngineRNUtils.convertJsonToMap(it) }
    } catch (e: Exception) {
      error("failed to get RE attribution: ${e.message}", "getREAttributionData")
      null
    }
  }
  /************** GDPR *****************/
  @ReactMethod
  override fun setGDPRArea(isGDPR:Boolean){
    log("isGDPR: $isGDPR","setGDPRArea")
    SolarEngineManager.getInstance().setGDPRArea(isGDPR)
  }

  /************** DistinctId *****************/
  @ReactMethod(isBlockingSynchronousMethod = true)
  override fun getDistinctIdBeforeInit(): String {
    log("", "getDistinctIdBeforeInit")
    return SolarEngineManager.getInstance()
      .getDistinctIdWithContext(reactApplicationContext)
  }

  @ReactMethod(isBlockingSynchronousMethod = true)
  override fun fetchDistinctId() :String{
    val distinctId = SolarEngineManager.getInstance().distinctId
    log("distinctId: $distinctId","fetchDistinctId")
    return distinctId
  }
  /************** VisitorID *****************/
  @ReactMethod
  override fun setVisitorID(visitorID:String){
    log("visitorID: $visitorID","setVisitorID")
    SolarEngineManager.getInstance().visitorID = visitorID
  }
  @ReactMethod(isBlockingSynchronousMethod = true)
  override fun fetchVisitor() :String{
    val visitorID = SolarEngineManager.getInstance().visitorID
    log("fetched visitorID: $visitorID","fetchVisitor")
    return visitorID
  }
  /************** AccountID *****************/
  @ReactMethod
  override fun login(accountID:String){
    log("accountID: $accountID","login")
    SolarEngineManager.getInstance().login(accountID)
  }
  @ReactMethod
  override fun logout(){
    log("","logout")
    SolarEngineManager.getInstance().logout();
  }
  @ReactMethod(isBlockingSynchronousMethod = true)
  override fun fetchAccount() :String{
    val accountID = SolarEngineManager.getInstance().accountID
    log("fetched accountID: $accountID","fetchAccount")
    return accountID
  }

  /************** SuperProperties *****************/
  @ReactMethod
  override fun setSuperProperties(superProperties:ReadableMap){
    log("superProperties: $superProperties","setSuperProperties")
    val context = reactApplicationContext
    val jObject = SolarEngineRNUtils.convertMapToJson(superProperties)

    val keys = jObject.keys()
    while (keys.hasNext()) {
      val key = keys.next()
      val value = jObject.opt(key)
      log("key: $key , value: $value","setSuperProperties")

      when (value) {
        is Int -> {
          SolarEngineManager.getInstance().setSuperProperties(context, key, value)
        }

        is Long -> {
          SolarEngineManager.getInstance().setSuperProperties(context,key,value)
        }

        is Float -> {
          SolarEngineManager.getInstance().setSuperProperties(context,key,value)
        }

        is Double -> {
          SolarEngineManager.getInstance().setSuperProperties(context,key,value)
        }

        is Boolean -> {
          SolarEngineManager.getInstance().setSuperProperties(context,key,value)
        }

        is String -> {
          SolarEngineManager.getInstance().setSuperProperties(context,key,value)
        }

        is JSONObject -> {
          SolarEngineManager.getInstance().setSuperProperties(context, key, value)
        }

        is JSONArray -> {
          SolarEngineManager.getInstance().setSuperProperties(context, key, value)
        }

        else -> {
          log("invalid type data, key: $key","setSuperProperties")
        }
      }

    }
  }
  @ReactMethod
  override fun unsetSuperProperty(key:String){
    log("key: $key","unsetSuperProperty")
    val context = reactApplicationContext
    SolarEngineManager.getInstance().unsetSuperProperty(context,key)
  }
  @ReactMethod
  override fun clearSuperProperties(){
    log("","clearSuperProperties")
    val context = reactApplicationContext
    SolarEngineManager.getInstance().clearSuperProperties(context)
  }

  /************** Properties for all Preset event *****************/
  @ReactMethod(isBlockingSynchronousMethod = true)
  override fun retrievePresetProperties() :WritableMap?{
    log("","retrievePresetProperties")

    val dataResult = SolarEngineManager.getInstance().presetProperties ?: return null

    // convert to JS object
    val readableMap = Arguments.createMap()
    val reactnativeData = SolarEngineRNUtils.convertJsonToMap(dataResult)
    readableMap.putMap("android_object_wrapper_key", reactnativeData)
    return readableMap
  }
  /************** Properties for specified Preset event *****************/
  @ReactMethod
  override fun setPresetProperties(eventTypeString:String,properties:ReadableMap?){
    log("properties: $properties","setPresetProperties")
    var appInstall = false
    var appStart = false
    var appEnd = false

    val eventType: Int? = eventTypeString.toIntOrNull()

    if (eventType != null) {
      if ((eventType and 1) == 1) appInstall = true
    }
    if (eventType != null) {
      if ((eventType and 2) == 2) appStart = true
    }
    if (eventType != null) {
      if ((eventType and 4) == 4) appEnd = true
    }

    val jObject = SolarEngineRNUtils.convertMapToJson(properties)

    if (appInstall && appStart && appEnd){
      SolarEngineManager.getInstance().setPresetEventProperties(PresetEventType.All,
        jObject)
      return
    }
    if (appInstall){
      SolarEngineManager.getInstance().setPresetEventProperties(PresetEventType.AppInstall,jObject)
    }
    if (appStart){
      SolarEngineManager.getInstance().setPresetEventProperties(PresetEventType.AppStart,jObject)
    }
    if (appEnd){
      SolarEngineManager.getInstance().setPresetEventProperties(PresetEventType.AppEnd,jObject)
    }
  }

  /************** Predefined Events *****************/
  @ReactMethod
  override fun trackAdImpressionWithAttributes(adImpressionEventAttribute:ReadableMap){
    log("adImpressionEventAttribute: $adImpressionEventAttribute","trackAdImpressionWithAttributes")

    val attribute:SEAdImpEventModel = SolarEngineEventAttribute.adImpressionEventAttribute(adImpressionEventAttribute)
    SolarEngineManager.getInstance().trackAdImpression(attribute)
  }
  @ReactMethod
  override fun trackAdClickWithAttributes(adClickEventAttribute:ReadableMap){
    log("adClickEventAttribute: $adClickEventAttribute","trackAdClickWithAttributes")
    val attribute: SEAdClickEventModel = SolarEngineEventAttribute.adClickEventAttribute(adClickEventAttribute)
    SolarEngineManager.getInstance().trackAdClick(attribute)
  }
  @ReactMethod
  override fun trackIAPWithAttributes(iapEventAttribute:ReadableMap){
    log("iapEventAttribute: $iapEventAttribute","trackIAPWithAttributes")
    val attribute: SEPurchaseEventModel = SolarEngineEventAttribute.iapEventAttribute(iapEventAttribute)
    SolarEngineManager.getInstance().trackPurchase(attribute)
  }
  @ReactMethod
  override fun trackAppAttrWithAttributes(appAttrEventAttribute:ReadableMap){
    log("appAttrEventAttribute: $appAttrEventAttribute","trackAppAttrWithAttributes")
    val attribute: SEAttrEventModel = SolarEngineEventAttribute.appAttrEventAttribute(appAttrEventAttribute)
    SolarEngineManager.getInstance().trackAttr(attribute)
  }
  @ReactMethod
  override fun trackOrderWithAttributes(orderEventAttribute:ReadableMap){
    log("orderEventAttribute: $orderEventAttribute","trackOrderWithAttributes")
    val attribute: SEOrderEventModel = SolarEngineEventAttribute.orderEventAttribute(orderEventAttribute)
    SolarEngineManager.getInstance().trackOrder(attribute)
  }
  @ReactMethod
  override fun trackRegisterWithAttributes(registerEventAttribute:ReadableMap){
    log("registerEventAttribute: $registerEventAttribute","trackRegisterWithAttributes")
    val attribute: SERegisterEventModel = SolarEngineEventAttribute.registerEventAttribute(registerEventAttribute)
    SolarEngineManager.getInstance().trackAppRegister(attribute)
  }
  @ReactMethod
  override fun trackLoginWithAttributes(loginEventAttribute:ReadableMap){
    log("loginEventAttribute: $loginEventAttribute","trackLoginWithAttributes")
    val attribute: SELoginEventModel = SolarEngineEventAttribute.loginEventAttribute(loginEventAttribute)
    SolarEngineManager.getInstance().trackAppLogin(attribute)
  }
  /************** Custom Event *****************/
  @ReactMethod
  override fun trackCustomEvent(eventName:String,customProperties:ReadableMap?, preProperties:ReadableMap?, eventAlias:String?){
    log("eventName: $eventName","trackCustomEvent")

    val attribute = SECustomEventModel()
    attribute.customEventName = eventName
    if (customProperties != null) {
      val jObject = SolarEngineRNUtils.convertMapToJson(customProperties)
      attribute.customProperties = jObject
    }
    if (preProperties != null) {
      val jObject = SolarEngineRNUtils.convertMapToJson(preProperties)
      attribute.preEventData = jObject
    }
    if (!eventAlias.isNullOrEmpty()) {
      attribute.setCustomEventAlias(eventAlias)
    }

    SolarEngineManager.getInstance().track(attribute)
  }

  /************** Duration Event *****************/
  @ReactMethod
  override fun eventStart(eventName:String){
    log("eventName: $eventName","eventStart")
    SolarEngineManager.getInstance().eventStart(eventName)
  }
  @ReactMethod
  override fun eventEnd(eventName:String,properties:ReadableMap?, eventAlias:String?){
    log("properties: $properties","eventEnd")
    val jObject = SolarEngineRNUtils.convertMapToJson(properties)
    val manager = SolarEngineManager.getInstance()
    if (!eventAlias.isNullOrEmpty()) {
      manager.eventFinish(eventName, jObject, eventAlias)
    } else {
      manager.eventFinish(eventName, jObject)
    }
  }
  /************** First-Time Event *****************/
  @ReactMethod
  override fun trackFirstEvent(firstCheckId:String,eventAttribute:ReadableMap){
    log("eventAttribute: $eventAttribute","trackFirstEvent")

    val sdkInnerType = eventAttribute.getString("sdk_inner_type")
    var attribute: SEBaseFirstEventModel? = null
    sdkInnerType?.let {
      attribute = when (it) {

        "Custom" -> SolarEngineFirstEvent.customEventAttribute(eventAttribute)
        "AdImpression" -> SolarEngineFirstEvent.adImpressionEventAttribute(eventAttribute)
        "AdClick" -> SolarEngineFirstEvent.adClickEventAttribute(eventAttribute)
        "IAP" -> SolarEngineFirstEvent.iapEventAttribute(eventAttribute)
        "AppAttr" -> SolarEngineFirstEvent.appAttrEventAttribute(eventAttribute)
        "Order" -> SolarEngineFirstEvent.orderEventAttribute(eventAttribute)
        "Register" -> SolarEngineFirstEvent.registerEventAttribute(eventAttribute)
        "Login" -> SolarEngineFirstEvent.loginEventAttribute(eventAttribute)
        else -> {
          val message = "eventAttribute invalid"
          throw IllegalArgumentException(message)
        }
      }
    }
    attribute?.checkId = firstCheckId
    SolarEngineManager.getInstance().trackFirstEvent(attribute)
  }
  /************** Set User Property *****************/
  @ReactMethod
  override fun userPropertiesInit(properties:ReadableMap){
    log("properties: $properties","userPropertiesInit")
    val jObject: JSONObject? = SolarEngineRNUtils.convertMapToJson(properties)
    SolarEngineManager.getInstance().userInit(jObject)
  }
  @ReactMethod
  override fun userPropertiesUpdate(properties:ReadableMap){
    log("properties: $properties","userPropertiesUpdate")
    val jObject: JSONObject? = SolarEngineRNUtils.convertMapToJson(properties)
    SolarEngineManager.getInstance().userUpdate(jObject)
  }
  @ReactMethod
  override fun userPropertiesAdd(properties:ReadableMap){
    log("properties: $properties","userPropertiesAdd")
    val jObject: JSONObject? = SolarEngineRNUtils.convertMapToJson(properties)
    SolarEngineManager.getInstance().userAdd(jObject)
  }
  @ReactMethod
  override fun userPropertiesUnset(properties: ReadableArray){
    log("properties: $properties ,  type is: ${properties::class}","userPropertiesUnset")

    val keys = SolarEngineRNUtils.readableArrayToStringArray(properties)
    SolarEngineManager.getInstance().userUnset(*keys)
  }
  @ReactMethod
  override fun userPropertiesAppend(properties:ReadableMap){
    log("properties: $properties","userPropertiesAppend")
    val jObject: JSONObject? = SolarEngineRNUtils.convertMapToJson(properties)
    SolarEngineManager.getInstance().userAppend(jObject)
  }
  @ReactMethod
  override fun userPropertiesDelete(deleteType: Double) {
    log("deleteType: $deleteType","userPropertiesDelete")
    var type = SEUserDeleteType.DELETE_BY_ACCOUNTID
    if (deleteType.toInt() == 1){
      type = SEUserDeleteType.DELETE_BY_ACCOUNTID
    }else if (deleteType.toInt() == 2){
      type = SEUserDeleteType.DELETE_BY_VISITORID
    }
    SolarEngineManager.getInstance().userDelete(type)
  }
  /************** Report Event Immediately *****************/
  @ReactMethod
  override fun reportEventimmediately(){
    log("","reportEventimmediately")
    SolarEngineManager.getInstance().reportEventImmediately()
  }
  /************** Deep Linking *****************/
  @ReactMethod
  override fun trackAppReEngagement(customProperties:ReadableMap){
    log("customProperties: $customProperties","trackAppReEngagement")
    val jObject: JSONObject? = SolarEngineRNUtils.convertMapToJson(customProperties)
    val model = SEAppReEngagementModel()
    model.setCustomProperties(jObject)
    SolarEngineManager.getInstance().trackAppReEngagement(model)
  }

  @ReactMethod
  override fun appDeeplinkOpenURL(urlString:String){
    log("urlString: $urlString","appDeeplinkOpenURL")
    val uri = Uri.parse(urlString)
    SolarEngineManager.getInstance().appDeeplinkOpenURI(uri)
  }

  @ReactMethod
  override fun setOaid(oaid:String?){
    log("oaid: $oaid","setOaid")
    try {
      val getOaidManagerClass = Class.forName("com.reyun.plugin.oaid.GetOaidManager")
      val getInstanceMethod = getOaidManagerClass.getMethod("getInstance")
      val instance = getInstanceMethod.invoke(null)
      val setOaidMethod = instance.javaClass.getMethod("setOaid", String::class.java)
      setOaidMethod.invoke(instance, oaid)
    } catch (e: Exception) {
      error("GetOaidManager SDK not exist, please set the sdk file correctly",
        "setOaid")
      e.printStackTrace()
    }
  }
  @ReactMethod
  override fun setGaid(gaid:String){
    log("gaid: $gaid","setGaid")
    SolarEngineManager.getInstance().setGaid(gaid)
  }
  @ReactMethod
  override fun setChannel(channel:String){
    log("channel: $channel","setChannel")
    SolarEngineManager.getInstance().setChannel(channel)
  }

  /************** RemoteConfig *****************/

  @ReactMethod
  override fun setDefaultConfig(configs:ReadableArray){
    //这里需要先toString() 然后再转JSONArray，否则会导致type为2时，是double类型（正确需要int类型才能set成功）
    var jsonString=SolarEngineRNUtils.convertArrayToJson(configs).toString();
    val jsonArray = JSONArray(jsonString)

    val enable = SolarEngineSingleton.getInstance().enableRemoteConfig()
    if (enable){
      try {
        RemoteConfigManager.getInstance().setRemoteDefaultConfig(jsonArray);
        log("setRemoteDefaultConfig", "setDefaultConfig")
      } catch (e: Exception) {
        error(remoteConfigDisabledMessage("setDefaultConfig"),"setDefaultConfig")
        e.printStackTrace()
      }
    }else{
      error(remoteConfigDisabledMessage("setDefaultConfig"),"setDefaultConfig")
    }

  }
  @ReactMethod
  override fun setRemoteConfigEventProperties(properties:ReadableMap){
    log("properties: $properties","setRemoteConfigEventProperties")
    val jObject: JSONObject? = SolarEngineRNUtils.convertMapToJson(properties)

    val enable = SolarEngineSingleton.getInstance().enableRemoteConfig()
    if (enable){
      try {
        RemoteConfigManager.getInstance().setRemoteConfigEventProperties(jObject);
        log("setRemoteConfigEventProperties success", "setRemoteConfigEventProperties")
      } catch (e: Exception) {
        error(remoteConfigDisabledMessage("setRemoteConfigEventProperties"),
          "setRemoteConfigEventProperties")
        e.printStackTrace()
      }
    }else{
      error(remoteConfigDisabledMessage("setRemoteConfigEventProperties"),
        "setRemoteConfigEventProperties")
    }
  }
  @ReactMethod
  override fun setRemoteConfigUserProperties(properties:ReadableMap){
    log("properties: $properties","setRemoteConfigUserProperties")
    val jObject: JSONObject? = SolarEngineRNUtils.convertMapToJson(properties)

    val enable = SolarEngineSingleton.getInstance().enableRemoteConfig()
    if (enable){
      try {
        RemoteConfigManager.getInstance().setRemoteConfigUserProperties(jObject);
        log("setRemoteConfigUserProperties success", "setRemoteConfigUserProperties")
      } catch (e: Exception) {
        error(remoteConfigDisabledMessage("setRemoteConfigUserProperties"),
          "setRemoteConfigUserProperties")
        e.printStackTrace()
      }
    }else{
      error(remoteConfigDisabledMessage("setRemoteConfigUserProperties"),"setRemoteConfigUserProperties")
    }
  }
  @ReactMethod
  override fun fastFetchRemoteConfigWithKey(key:String, completion: Callback) {
    log("key: $key","fastFetchRemoteConfigWithKey")

    val enable = SolarEngineSingleton.getInstance().enableRemoteConfig()
    if (enable){
      try {
        val result = RemoteConfigManager.getInstance().fastFetchRemoteConfig(key);
        var reactnativeData = result
        if (result is JSONObject){
          reactnativeData = SolarEngineRNUtils.convertJsonToMap(result as? JSONObject)
        }
        log("key: $key , result: $result ","fastFetchRemoteConfigWithKey")
        completion.invoke(reactnativeData)
      } catch (e: Exception) {
        e.printStackTrace()
        error(remoteConfigDisabledMessage("fastFetchRemoteConfigWithKey"),
          "fastFetchRemoteConfigWithKey")

        completion.invoke(null)
      }
    }else{
      error(remoteConfigDisabledMessage("fastFetchRemoteConfigWithKey"),"fastFetchRemoteConfigWithKey")
      completion.invoke(null)
    }
  }
  @ReactMethod
  override fun fastFetchRemoteConfig(completion: Callback) {
    log("","fastFetchRemoteConfig")

    val enable = SolarEngineSingleton.getInstance().enableRemoteConfig()
    if (enable){
      try {

        val result = RemoteConfigManager.getInstance().fastFetchRemoteConfig()
        log("result fastFetchRemoteConfig: $result", "fastFetchRemoteConfig")
        val reactnativeData = SolarEngineRNUtils.convertJsonToMap(result as? JSONObject)
        completion.invoke(reactnativeData)
      } catch (e: Exception) {
        e.printStackTrace()
        error(remoteConfigDisabledMessage("fastFetchRemoteConfig"),
          "fastFetchRemoteConfig")
        completion.invoke(null)
      }
    }else{
      error(remoteConfigDisabledMessage("fastFetchRemoteConfig"),"fastFetchRemoteConfig")
      completion.invoke(null)
    }

  }
  @ReactMethod
  override fun asyncFetchRemoteConfigWithKey(key:String, completion: Callback) {
    log("key: $key","asyncFetchRemoteConfigWithKey")
    val enable = SolarEngineSingleton.getInstance().enableRemoteConfig()
    if (enable){
      RemoteConfigManager.getInstance().asyncFetchRemoteConfig(key, object : OnRemoteConfigReceivedData {
        override fun onResult(result: Any?) {
          log("result: $result", "asyncFetchRemoteConfigWithKey")
          if (result is JSONObject){
            val reactnativeData = SolarEngineRNUtils.convertJsonToMap(result as? JSONObject)
            completion.invoke(reactnativeData)
          }else{
            completion.invoke(result)
          }

        }
      })
    }else{
      error(remoteConfigDisabledMessage("asyncFetchRemoteConfigWithKey"),"asyncFetchRemoteConfigWithKey")
      completion.invoke(null)
    }
  }

  @ReactMethod
  override fun requestTrackingAuthorization(callback: Callback?){
    ;//Android don't support
  }

  @ReactMethod
  override fun updatePostbackConversionValue(
    type: Double,
    conversionValue: Double,
    coarseValue: String?,
    lockWindow: Boolean,
    callback: Callback?
  ){
    ;//Android don't support
  }

  @ReactMethod
  override fun asyncFetchRemoteConfig(completion: Callback) {
    log("", "asyncFetchRemoteConfig")
    val enable = SolarEngineSingleton.getInstance().enableRemoteConfig()
    if (enable) {
      RemoteConfigManager.getInstance().asyncFetchRemoteConfig(object : OnRemoteConfigReceivedGenericsData<JSONObject> {
        override fun onResult(result: JSONObject) {
          log("result: $result", "asyncFetchRemoteConfig")
          val reactnativeData = SolarEngineRNUtils.convertJsonToMap(result as? JSONObject)
          completion.invoke(reactnativeData)
        }
      })
    }else{
      error(remoteConfigDisabledMessage("asyncFetchRemoteConfig"),"asyncFetchRemoteConfig")
      completion.invoke(null)
    }

  }

}
