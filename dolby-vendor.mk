#
# SPDX-FileCopyrightText: The LineageOS Project
# SPDX-License-Identifier: Apache-2.0
#

PRODUCT_SOONG_NAMESPACES += \
    vendor/dolby

PRODUCT_COPY_FILES += \
    vendor/dolby/proprietary/vendor/etc/media_codecs_dolby_audio.xml:$(TARGET_COPY_OUT_VENDOR)/etc/media_codecs_dolby_audio.xml

# DMS AIDL
PRODUCT_PACKAGES += \
    libdapparamstorage \
    libdlbdsservice \
    libdlbpreg \
    libdmshal \
    vendor.dolby.dms-V1-ndk \
    vendor.dolby.hardware.dms@2.0 \
    vendor.dolby.dms.service

# Codec2 AIDL
PRODUCT_PACKAGES += \
    libcodec2_soft_ac4dec \
    libcodec2_soft_ddpdec \
    libcodec2_store_dolby \
    libdeccfg \
    vendor.dolby.media.c2-default-service-dax

# SoundFX AIDL
PRODUCT_PACKAGES += \
    libaudio_aidl_conversion_common_ndk.vendor \
    libaudio_aidl_conversion_common_ndk_prebuilt \
    libdlbvolaidl \
    libswdapaidl \
    libswgamedapaidl

# Spatializer (opt-in)
ifeq ($(TARGET_USES_DOLBY_SPATIALIZER),true)
PRODUCT_PACKAGES += \
    libspatializerparamstorage \
    libswspatializeraidl
endif
