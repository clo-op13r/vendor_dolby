#
# SPDX-FileCopyrightText: The LineageOS Project
# SPDX-License-Identifier: Apache-2.0
#

$(call inherit-product, vendor/dolby/dolby-vendor.mk)

DOLBY_PATH := vendor/dolby

# Configs
PRODUCT_COPY_FILES += \
    $(DOLBY_PATH)/configs/dolby/dax-default.xml:$(TARGET_COPY_OUT_VENDOR)/etc/dolby/dax-default.xml

ifeq ($(TARGET_USES_DOLBY_SPATIALIZER),true)
PRODUCT_COPY_FILES += \
    $(DOLBY_PATH)/configs/dolby/dax-default-spatializer.xml:$(TARGET_COPY_OUT_VENDOR)/etc/dolby/dax-default-spatializer.xml
endif

# Init
PRODUCT_PACKAGES += \
    init.dolby.rc

# DolbyManager
PRODUCT_PACKAGES += \
    DolbyManager

# VINTF
DEVICE_FRAMEWORK_COMPATIBILITY_MATRIX_FILE += \
    $(DOLBY_PATH)/configs/vintf/compatibility_matrix_dolby.xml \
    $(DOLBY_PATH)/configs/vintf/compatibility_matrix_dolby_c2.xml
