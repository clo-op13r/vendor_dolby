# Dolby Atmos (AIDL)

Sony Xperia 1 VII (`pdx256`, `DAX3_3.7.0.8_r1`) AIDL Dolby Atmos stack with in-tree Material 3 Expressive `DolbyManager`.

## Included Components

- **DMS (AIDL)**: `vendor.dolby.dms.service` (`vendor.dolby.dms.IDms/default`), `libdmshal`, `libdlbdsservice`, `libdapparamstorage`, `libdlbpreg`
- **Codec2 (AIDL)**: `vendor.dolby.media.c2-default-service-dax` (`android.hardware.media.c2.IComponentStore/default9`), `libcodec2_store_dolby`, `libcodec2_soft_ac4dec`, `libcodec2_soft_ddpdec`, `libdeccfg`
- **SoundFX (AIDL)**: `libswdapaidl`, `libdlbvolaidl`, `libswgamedapaidl`, `libaudio_aidl_conversion_common_ndk_prebuilt`
- **Spatializer (opt-in)**: `libswspatializeraidl`, `libspatializerparamstorage`, `dax-default-spatializer.xml`
- **App**: `DolbyManager` (`co.aospa.dolby`)

## Device Integration

1. Inherit `dolby.mk` in your `device.mk` / `common.mk`:

```makefile
$(call inherit-product, vendor/dolby/dolby.mk)
```

   To also include Dolby Spatializer, set `TARGET_USES_DOLBY_SPATIALIZER := true` **before** inheriting `dolby.mk`:

```makefile
TARGET_USES_DOLBY_SPATIALIZER := true
$(call inherit-product, vendor/dolby/dolby.mk)
```

2. Include `BoardConfigVendor.mk` in your `BoardConfig.mk` (keep `DEVICE_FRAMEWORK_COMPATIBILITY_MATRIX_FILE +=`):

```makefile
include vendor/dolby/BoardConfigVendor.mk
```

3. Include Dolby audio codecs in `media_codecs.xml`:

```xml
<Include href="media_codecs_dolby_audio.xml" />
```

4. Register the AIDL effects in `audio_effects_config.xml`:

```xml
<library name="dap" path="libswdapaidl.so"/>
<library name="dvl" path="libdlbvolaidl.so"/>
<library name="gamedap" path="libswgamedapaidl.so"/>

<effect name="dap" library="dap" uuid="9d4921da-8225-4f29-aefa-39537a04bcaa" type="fa81de0e-588b-11ed-9b6a-0242ac120002"/>
<effect name="dlb_music_listener" library="dvl" uuid="40f66c8b-5aa5-4345-8919-53ec431aaa98" type="fa81de0e-588b-11ed-9b6a-0242ac120002"/>
<effect name="dlb_ring_listener" library="dvl" uuid="21d14087-558a-4f21-94a9-5002dce64bce" type="fa81de0e-588b-11ed-9b6a-0242ac120002"/>
<effect name="dlb_alarm_listener" library="dvl" uuid="6aff229c-30c6-4cc8-9957-dbfe5c1bd7f6" type="fa81de0e-588b-11ed-9b6a-0242ac120002"/>
<effect name="gamedap" library="gamedap" uuid="3783c334-d3a0-4d13-874f-0032e5fb80e2" type="fa81de0e-588b-11ed-9b6a-0242ac120002"/>
```

   If `TARGET_USES_DOLBY_SPATIALIZER := true` is enabled, also register:

```xml
<library name="spatializer" path="libswspatializeraidl.so"/>
<effect name="spatializer" library="spatializer" uuid="ccd4cf09-a79d-46c2-9aae-06a1698d6c8f" type="fa81de0e-588b-11ed-9b6a-0242ac120002"/>
```

## Credits

- **AIDL Dolby blobs & binary fixes**: `hellobbn` (Sony device check bypass), Dodge-CLO, `Saikiran` (spatializer vtable fix), `Joey`, `Thomas` (Android 17 C2 fix), Sony `pdx256` (`PinkSerenity`), Xiaomi `kunzite`
- **DolbyManager**: Paranoid Android (`Adithya R`), FlamingoOS (`Abhay Singh Gill`, `Ghosuto`), `Bruno Martins`, `Pranav Vashi`, `Sarthak Roy`, `Fabian Leutenegger`, `Henrique Silva`
- **EQ UX**: `Thomas W.` (Wavelet UX reference)
- **DAX tuning & base**: `K R I S H N A`, `John Galt`, `Omar Aguilar`, `someone5678`, `basamaryan`
