package com.staryo.catgo.feature.admin.service.profile

import com.staryo.catgo.db.TestDatabase
import com.staryo.catgo.enums.DetectionIdentityState
import com.staryo.catgo.feature.admin.AdminRows
import com.staryo.catgo.feature.admin.repository.AdminRepository
import com.staryo.catgo.feature.cat.repository.CatRepository
import com.staryo.catgo.feature.zone.repository.ZoneRepository
import com.staryo.catgo.storage.LocalImageUrls
import kotlin.test.Test
import kotlin.test.assertEquals

class AdminProfileServiceTest {
    @Test
    fun everyProfileIsListedWithAllPhotosAndTheirStates() {
        val database = TestDatabase.fresh()
        val rows = AdminRows(database)
        val service = AdminProfileService(database, AdminRepository(), CatRepository(), ZoneRepository(), LocalImageUrls("http://test"))
        val gary = rows.profile("Gary")
        rows.photo(gary, DetectionIdentityState.CONFIRMED)
        rows.photo(gary, DetectionIdentityState.SUSPECTED)
        
        val unconfirmed = rows.profile()
        rows.photo(unconfirmed, DetectionIdentityState.WILD)

        val profiles = service.profiles().associateBy { it.id }
        
        assertEquals(setOf(gary, unconfirmed), profiles.keys)
        assertEquals(
            setOf(DetectionIdentityState.CONFIRMED, DetectionIdentityState.SUSPECTED),
            profiles.getValue(gary).photos.map { it.state }.toSet(),
        )
        assertEquals("Gary", profiles.getValue(gary).displayName)
        assertEquals(DetectionIdentityState.WILD, profiles.getValue(unconfirmed).photos.single().state)
    }
}
