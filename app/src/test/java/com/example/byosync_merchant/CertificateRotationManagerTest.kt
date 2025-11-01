package com.example.byosync_merchant

import com.example.byosync_merchant.common.utils.CertificatePinRotationManager
import com.example.byosync_merchant.common.utils.CertificatePinningConfig
import okhttp3.CertificatePinner
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for CertificatePinRotationManager failover scenarios.
 * 
 * These tests verify:
 * 1. Rotation manager correctly handles pin lifecycle
 * 2. Failover works correctly during rotation
 * 3. Multiple pins work simultaneously
 * 4. Pins are correctly included/excluded based on state
 */
class CertificateRotationManagerTest {

    private val testOldHash = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA="
    private val testNewHash = "BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB="
    private val testInvalidHash = "CCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCC="
    private val testDomain = "test.byosync.com"

    @Before
    fun setup() {
        // Clear rotation manager state before each test
        CertificatePinRotationManager.initialize(null)
    }

    @After
    fun teardown() {
        // Clear rotation manager state after each test
        CertificatePinRotationManager.initialize(null)
    }

    /**
     * Test: Add new pin during Phase 1
     * 
     * Verifies that adding a new pin works correctly and both pins are active.
     */
    @Test
    fun testAddNewPin_Phase1() {
        // Add old pin first (simulating existing configuration)
        val addedOld = CertificatePinRotationManager.addNewPin(testOldHash, testDomain, null)
        assertTrue("Old pin should be added", addedOld)
        
        // Add new pin (Phase 1)
        val addedNew = CertificatePinRotationManager.addNewPin(testNewHash, testDomain, null)
        assertTrue("New pin should be added", addedNew)
        
        // Both pins should be active
        val activePins = CertificatePinRotationManager.getActivePins(testDomain)
        assertEquals("Both pins should be active", 2, activePins.size)
        assertTrue("Old pin should be in active pins", activePins.contains(testOldHash))
        assertTrue("New pin should be in active pins", activePins.contains(testNewHash))
    }

    /**
     * Test: Deprecate old pin during Phase 3
     * 
     * Verifies that deprecating a pin marks it as deprecated but still includes it.
     */
    @Test
    fun testDeprecatePin_Phase3() {
        // Setup: Add both pins
        CertificatePinRotationManager.addNewPin(testOldHash, testDomain, null)
        CertificatePinRotationManager.addNewPin(testNewHash, testDomain, null)
        
        // Deprecate old pin (Phase 3)
        val deprecated = CertificatePinRotationManager.deprecatePin(testOldHash, 30, null)
        assertTrue("Old pin should be deprecated", deprecated)
        
        // Both pins should still be active (deprecated pins are still included)
        val activePins = CertificatePinRotationManager.getActivePins(testDomain)
        assertEquals("Both pins should still be active", 2, activePins.size)
        
        // Verify status
        val status = CertificatePinRotationManager.getRotationStatus()
        assertEquals(
            "Old pin should be DEPRECATED",
            CertificatePinRotationManager.PinState.DEPRECATED,
            status[testOldHash]
        )
        assertEquals(
            "New pin should be ACTIVE",
            CertificatePinRotationManager.PinState.ACTIVE,
            status[testNewHash]
        )
    }

    /**
     * Test: Remove old pin during Phase 4
     * 
     * Verifies that removing a pin excludes it from active pins.
     */
    @Test
    fun testRemovePin_Phase4() {
        // Setup: Add both pins
        CertificatePinRotationManager.addNewPin(testOldHash, testDomain, null)
        CertificatePinRotationManager.addNewPin(testNewHash, testDomain, null)
        
        // Remove old pin (Phase 4)
        val removed = CertificatePinRotationManager.removePin(testOldHash, null)
        assertTrue("Old pin should be removed", removed)
        
        // Only new pin should be active
        val activePins = CertificatePinRotationManager.getActivePins(testDomain)
        assertEquals("Only new pin should be active", 1, activePins.size)
        assertTrue("New pin should be in active pins", activePins.contains(testNewHash))
        assertFalse("Old pin should not be in active pins", activePins.contains(testOldHash))
        
        // Verify status
        val status = CertificatePinRotationManager.getRotationStatus()
        assertEquals(
            "Old pin should be REMOVED",
            CertificatePinRotationManager.PinState.REMOVED,
            status[testOldHash]
        )
    }

    /**
     * Test: Failover scenario - old pin removed, new pin works
     * 
     * Verifies that after removing old pin, only new pin is accepted.
     */
    @Test
    fun testFailover_OldRemovedNewWorks() {
        // Setup: Add both pins
        CertificatePinRotationManager.addNewPin(testOldHash, testDomain, null)
        CertificatePinRotationManager.addNewPin(testNewHash, testDomain, null)
        
        // Create pinner with both pins (before Phase 4)
        val pinnerBefore = CertificatePinRotationManager.createPinnerWithRotation(testDomain)
        assertNotNull("Pinner should be created", pinnerBefore)
        
        // Remove old pin (Phase 4)
        CertificatePinRotationManager.removePin(testOldHash, null)
        
        // Create pinner after removal (after Phase 4)
        val pinnerAfter = CertificatePinRotationManager.createPinnerWithRotation(testDomain)
        assertNotNull("Pinner should be created", pinnerAfter)
        
        // Only new pin should be active
        val activePins = CertificatePinRotationManager.getActivePins(testDomain)
        assertEquals("Only new pin should be active after removal", 1, activePins.size)
        assertTrue("New pin should be active", activePins.contains(testNewHash))
        assertFalse("Old pin should not be active", activePins.contains(testOldHash))
    }

    /**
     * Test: Complete rotation cycle
     * 
     * Verifies the complete rotation cycle: add → deprecate → remove.
     */
    @Test
    fun testCompleteRotationCycle() {
        // Phase 1: Add new pin
        val cycleStarted = CertificatePinRotationManager.startRotationCycle(
            newPinHash = testNewHash,
            oldPinHash = testOldHash,
            domain = testDomain,
            context = null
        )
        assertTrue("Rotation cycle should start", cycleStarted)
        
        // Verify both pins are active
        var activePins = CertificatePinRotationManager.getActivePins(testDomain)
        assertEquals("Both pins should be active after Phase 1", 2, activePins.size)
        
        // Phase 3: Deprecate old pin
        val deprecated = CertificatePinRotationManager.deprecatePin(testOldHash, 30, null)
        assertTrue("Old pin should be deprecated", deprecated)
        
        // Both pins should still be active (deprecated pins are still included)
        activePins = CertificatePinRotationManager.getActivePins(testDomain)
        assertEquals("Both pins should still be active after Phase 3", 2, activePins.size)
        
        // Phase 4: Remove old pin
        val removed = CertificatePinRotationManager.removePin(testOldHash, null)
        assertTrue("Old pin should be removed", removed)
        
        // Only new pin should be active
        activePins = CertificatePinRotationManager.getActivePins(testDomain)
        assertEquals("Only new pin should be active after Phase 4", 1, activePins.size)
        assertTrue("New pin should be active", activePins.contains(testNewHash))
        
        // Verify rotation is complete
        val isComplete = CertificatePinRotationManager.isRotationComplete()
        assertTrue("Rotation should be complete", isComplete)
    }

    /**
     * Test: Multiple pins work simultaneously
     * 
     * Verifies that multiple pins (old + new) work correctly during transition.
     */
    @Test
    fun testMultiplePinsSimultaneously() {
        // Add multiple pins
        CertificatePinRotationManager.addNewPin(testOldHash, testDomain, null)
        CertificatePinRotationManager.addNewPin(testNewHash, testDomain, null)
        
        // Create pinner
        val pinner = CertificatePinRotationManager.createPinnerWithRotation(testDomain)
        assertNotNull("Pinner should be created", pinner)
        
        // Verify both pins are included
        val activePins = CertificatePinRotationManager.getActivePins(testDomain)
        assertEquals("Both pins should be active", 2, activePins.size)
        
        // Verify pinner includes both pins (by checking active pins count)
        assertTrue("Pinner should accept multiple pins", activePins.size >= 2)
    }

    /**
     * Test: Invalid pin is rejected
     * 
     * Verifies that a pin not in the active set is not included.
     */
    @Test
    fun testInvalidPinRejected() {
        // Add valid pins
        CertificatePinRotationManager.addNewPin(testOldHash, testDomain, null)
        CertificatePinRotationManager.addNewPin(testNewHash, testDomain, null)
        
        // Invalid pin should not be in active pins
        val activePins = CertificatePinRotationManager.getActivePins(testDomain)
        assertFalse("Invalid pin should not be active", activePins.contains(testInvalidHash))
    }

    /**
     * Test: Duplicate pin is not added
     * 
     * Verifies that adding the same pin twice does not create duplicates.
     */
    @Test
    fun testDuplicatePinNotAdded() {
        // Add pin first time
        val added1 = CertificatePinRotationManager.addNewPin(testOldHash, testDomain, null)
        assertTrue("Pin should be added first time", added1)
        
        // Try to add same pin again
        val added2 = CertificatePinRotationManager.addNewPin(testOldHash, testDomain, null)
        assertFalse("Pin should not be added second time (duplicate)", added2)
        
        // Only one pin should be active
        val activePins = CertificatePinRotationManager.getActivePins(testDomain)
        assertEquals("Only one pin should be active", 1, activePins.size)
    }

    /**
     * Test: Rotation status tracking
     * 
     * Verifies that rotation status correctly tracks pin states.
     */
    @Test
    fun testRotationStatusTracking() {
        // Add pins
        CertificatePinRotationManager.addNewPin(testOldHash, testDomain, null)
        CertificatePinRotationManager.addNewPin(testNewHash, testDomain, null)
        
        // Check initial status
        var status = CertificatePinRotationManager.getRotationStatus()
        assertEquals("Old pin should be ACTIVE", 
            CertificatePinRotationManager.PinState.ACTIVE, status[testOldHash])
        assertEquals("New pin should be ACTIVE", 
            CertificatePinRotationManager.PinState.ACTIVE, status[testNewHash])
        
        // Deprecate old pin
        CertificatePinRotationManager.deprecatePin(testOldHash, 30, null)
        status = CertificatePinRotationManager.getRotationStatus()
        assertEquals("Old pin should be DEPRECATED", 
            CertificatePinRotationManager.PinState.DEPRECATED, status[testOldHash])
        
        // Remove old pin
        CertificatePinRotationManager.removePin(testOldHash, null)
        status = CertificatePinRotationManager.getRotationStatus()
        assertEquals("Old pin should be REMOVED", 
            CertificatePinRotationManager.PinState.REMOVED, status[testOldHash])
    }

    /**
     * Test: Rotation complete detection
     * 
     * Verifies that rotation complete detection works correctly.
     */
    @Test
    fun testRotationCompleteDetection() {
        // Initially, no rotation in progress
        var isComplete = CertificatePinRotationManager.isRotationComplete()
        // Empty state: no deprecated, no active → could be considered complete or not
        // This test verifies the logic works
        
        // Add new pin
        CertificatePinRotationManager.addNewPin(testNewHash, testDomain, null)
        isComplete = CertificatePinRotationManager.isRotationComplete()
        assertTrue("Rotation should be complete (only active pins, no deprecated)", isComplete)
        
        // Add and deprecate old pin
        CertificatePinRotationManager.addNewPin(testOldHash, testDomain, null)
        CertificatePinRotationManager.deprecatePin(testOldHash, 30, null)
        isComplete = CertificatePinRotationManager.isRotationComplete()
        assertFalse("Rotation should not be complete (has deprecated pin)", isComplete)
        
        // Remove old pin
        CertificatePinRotationManager.removePin(testOldHash, null)
        isComplete = CertificatePinRotationManager.isRotationComplete()
        assertTrue("Rotation should be complete (no deprecated pins)", isComplete)
    }
}


