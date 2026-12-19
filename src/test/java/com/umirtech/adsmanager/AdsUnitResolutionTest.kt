package com.umirtech.adsmanager

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdsUnitResolutionTest {

    @Test
    fun unconfiguredNativeUnitsFollowHostDebuggable() {
        AdsManager.configOrNull = null
        AdsManager.hostDebuggable = false
        try {
            assertEquals(null, AdsManager.resolvedImageUnitId())
            assertEquals(null, AdsManager.resolvedVideoUnitId())
            assertEquals(null, AdsManager.resolvedInterstitialUnitId())
            assertEquals(null, AdsManager.resolvedRewardedUnitId())

            AdsManager.hostDebuggable = true
            assertEquals(AdsManager.TEST_NATIVE_UNIT_ID, AdsManager.resolvedImageUnitId())
            assertEquals(AdsManager.TEST_NATIVE_UNIT_ID, AdsManager.resolvedVideoUnitId())
            assertEquals(AdsManager.TEST_INTERSTITIAL_UNIT_ID, AdsManager.resolvedInterstitialUnitId())
            assertEquals(AdsManager.TEST_REWARDED_UNIT_ID, AdsManager.resolvedRewardedUnitId())
        } finally {
            AdsManager.configOrNull = null
            AdsManager.hostDebuggable = false
        }
    }

    @Test
    fun debuggableHostUsesTestUnitsOverConfiguredIds() {
        AdsManager.hostDebuggable = true
        AdsManager.configOrNull = AdsManagerConfig(
            imageNativeUnitId = "ca-app-pub-0000000000000000/0000000001",
            videoNativeUnitId = "ca-app-pub-0000000000000000/0000000002",
            interstitialUnitId = "ca-app-pub-0000000000000000/0000000003",
            rewardedUnitId = "ca-app-pub-0000000000000000/0000000004",
        )
        try {
            assertEquals(AdsManager.TEST_NATIVE_UNIT_ID, AdsManager.resolvedImageUnitId())
            assertEquals(AdsManager.TEST_NATIVE_UNIT_ID, AdsManager.resolvedVideoUnitId())
            assertEquals(AdsManager.TEST_INTERSTITIAL_UNIT_ID, AdsManager.resolvedInterstitialUnitId())
            assertEquals(AdsManager.TEST_REWARDED_UNIT_ID, AdsManager.resolvedRewardedUnitId())
        } finally {
            AdsManager.configOrNull = null
            AdsManager.hostDebuggable = false
        }
    }

    @Test
    fun releaseHostUsesConfiguredUnits() {
        AdsManager.hostDebuggable = false
        AdsManager.configOrNull = AdsManagerConfig(
            imageNativeUnitId = "ca-app-pub-0000000000000000/0000000001",
            videoNativeUnitId = "ca-app-pub-0000000000000000/0000000002",
            interstitialUnitId = "ca-app-pub-0000000000000000/0000000003",
            rewardedUnitId = "ca-app-pub-0000000000000000/0000000004",
        )
        try {
            assertEquals("ca-app-pub-0000000000000000/0000000001", AdsManager.resolvedImageUnitId())
            assertEquals("ca-app-pub-0000000000000000/0000000002", AdsManager.resolvedVideoUnitId())
            assertEquals("ca-app-pub-0000000000000000/0000000003", AdsManager.resolvedInterstitialUnitId())
            assertEquals("ca-app-pub-0000000000000000/0000000004", AdsManager.resolvedRewardedUnitId())
        } finally {
            AdsManager.configOrNull = null
            AdsManager.hostDebuggable = false
        }
    }

    @Test
    fun unsetImageUnitDropsRowAdSlotsInRelease() {
        AdsManager.hostDebuggable = false
        AdsManager.configOrNull = AdsManagerConfig(imageNativeUnitId = null, videoNativeUnitId = null)
        try {
            val entries = buildAdsCombinedDisplayList(listOf("a", "b", "c", "d"), adInterval = 2)
            assertFalse(entries.any { it is ListEntry.NativeAdItem })
        } finally {
            AdsManager.configOrNull = null
            AdsManager.hostDebuggable = false
        }
    }

    @Test
    fun configuredImageUnitInterleavesRowAdSlots() {
        AdsManager.hostDebuggable = false
        AdsManager.configOrNull = AdsManagerConfig(
            imageNativeUnitId = "ca-app-pub-0000000000000000/0000000000",
            videoNativeUnitId = "ca-app-pub-0000000000000000/0000000000",
        )
        try {
            val entries = buildAdsCombinedDisplayList(listOf("a", "b", "c", "d"), adInterval = 2)
            assertTrue(entries.any { it is ListEntry.NativeAdItem })
        } finally {
            AdsManager.configOrNull = null
            AdsManager.hostDebuggable = false
        }
    }
}
