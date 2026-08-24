package com.aigirlfriend.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class PersonaRepositoryTest {

    @Test
    fun testDefaultPersonasExist() {
        val personas = PersonaRepository.defaultPersonas
        assertEquals(2, personas.size)

        val priya = personas.find { it.id == "priya_hinglish" }
        assertNotNull(priya)
        assertEquals("Priya", priya?.name)
        assertEquals("Hinglish (Hindi + English)", priya?.language)

        val ananya = personas.find { it.id == "ananya_telglish" }
        assertNotNull(ananya)
        assertEquals("Ananya", ananya?.name)
        assertEquals("Telglish (Telugu + English)", ananya?.language)
    }
}
