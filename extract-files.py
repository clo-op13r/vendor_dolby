#!/usr/bin/env -S PYTHONPATH=../../../tools/extract-utils python3
#
# SPDX-FileCopyrightText: 2025-2026 The LineageOS Project
# SPDX-License-Identifier: Apache-2.0
#

from extract_utils.fixups_blob import (
    blob_fixup,
    blob_fixups_user_type,
)

from extract_utils.main import (
    ExtractUtils,
    ExtractUtilsModule,
)

blob_fixups: blob_fixups_user_type = {
    'vendor/bin/hw/vendor.dolby.media.c2-default-service-dax': blob_fixup()
        # Patch AIDL (0x150 -> 0x160) and HIDL (0x110 -> 0x120) ComponentStore sizes for Android 17
        .binary_regex_replace(
            rb'\x71\x03\x00\x94\x00\*\x80\x52\xf3\x03\x00\x94',
            b'\x71\x03\x00\x94\x00\x2c\x80\x52\xf3\x03\x00\x94',
        )
        .binary_regex_replace(
            rb'\x0e\x03\x00\x94\x00\x22\x80\x52\x3c\x03\x00\x94',
            b'\x0e\x03\x00\x94\x00\x24\x80\x52\x3c\x03\x00\x94',
        ),
    'vendor/lib64/soundfx/libswdapaidl.so': blob_fixup()
        .replace_needed(
            'libaudio_aidl_conversion_common_ndk.so',
            'libaudio_aidl_conversion_common_ndk_prebuilt.so',
        )
        # Bypass Sony device check (dolby::DlbGenClass2::check) in DapSwEffectContext::init
        .binary_regex_replace(
            rb'\x84\xdc\x0a\x91\xa3\x02\x00\x12\x21\x00\x80\x52',
            b'\x84\xdc\x0a\x91\x23\x00\x80\x52\x21\x00\x80\x52',
        )
        # Use SL_IID_DAP descriptor type so AudioFlinger does not suspend global DAP
        .binary_regex_replace(
            rb'fa81dbde-588b-11ed-9b6a-0242ac120002',
            b'46d279d9-9be7-453d-9d7c-ef937f675587',
        ),
    'vendor/lib64/soundfx/libswgamedapaidl.so': blob_fixup()
        .replace_needed(
            'libaudio_aidl_conversion_common_ndk.so',
            'libaudio_aidl_conversion_common_ndk_prebuilt.so',
        )
        # Bypass Sony device check (dolby::DlbGenClass2::check)
        .binary_regex_replace(
            rb'\x84\x64\x0a\x91\xa3\x02\x00\x12\xe1\x03\x1f\*',
            b'\x84\x64\x0a\x91\x23\x00\x80\x52\xe1\x03\x1f\x2a',
        ),
    'vendor/lib64/soundfx/libswspatializeraidl.so': blob_fixup()
        .replace_needed(
            'libaudio_aidl_conversion_common_ndk.so',
            'libaudio_aidl_conversion_common_ndk_prebuilt.so',
        )
        # Fix 8 IDmsHal vtable call sites shifted by one slot against shipped libdmshal
        .binary_regex_replace(
            rb'\x88\xa8\x72\x08\x21\x40\xf9\x00\x01',
            b'\x88\xa8\x72\x08\x25\x40\xf9\x00\x01',
        )
        .binary_regex_replace(
            rb'\x17\x9f\x1a\x08\x21\x40\xf9\x00\x01',
            b'\x17\x9f\x1a\x08\x25\x40\xf9\x00\x01',
        )
        .binary_regex_replace(
            rb'\x22\x0b\x91\x08\x51\x40\xf9\x00\x01',
            b'\x22\x0b\x91\x08\x55\x40\xf9\x00\x01',
        )
        .binary_regex_replace(
            rb'\x00\x40\xf9\x08\x59\x40\xf9\x00\x01',
            b'\x00\x40\xf9\x08\x5d\x40\xf9\x00\x01',
        )
        .binary_regex_replace(
            rb'\x00\x40\xf9\x08\x55\x40\xf9\x00\x01',
            b'\x00\x40\xf9\x08\x59\x40\xf9\x00\x01',
        )
        .binary_regex_replace(
            rb'\x00\x40\xf9\x08\x4d\x40\xf9\x00\x01',
            b'\x00\x40\xf9\x08\x51\x40\xf9\x00\x01',
        )
        .binary_regex_replace(
            rb'\?\x00\x39\x08\x31\x40\xf9\x00\x01',
            b'\x3f\x00\x39\x08\x35\x40\xf9\x00\x01',
        )
        .binary_regex_replace(
            rb'\x03\x15\*\x08\x35\x40\xf9\x00\x01',
            b'\x03\x15\x2a\x08\x39\x40\xf9\x00\x01',
        )
        # Bypass Sony device check (dolby::DlbGenClass2::check)
        .binary_regex_replace(
            rb'\x84\x40\x0b\x91\xa3\x02\x00\x12\xe1\x03\x00\xb2',
            b'\x84\x40\x0b\x91\x23\x00\x80\x52\xe1\x03\x00\xb2',
        ),
}  # fmt: skip

module = ExtractUtilsModule(
    'dolby',
    'sony',
    blob_fixups=blob_fixups,
    device_rel_path='vendor/dolby',
)

if __name__ == '__main__':
    utils = ExtractUtils.device(module)
    utils.run()
