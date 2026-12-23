package com.appversal.appstorys

import com.appversal.appstorys.api.SurveyLogic
import com.appversal.appstorys.ui.matchSurveyLogic
import org.junit.Assert.assertEquals
import org.junit.Test

class SurveyLogicTest {
    private val logic = listOf(
        SurveyLogic("Question 3", listOf("B")),
        SurveyLogic("thank-you", listOf("C", "D")),
    )

    @Test
    fun anySelectedOptionTriggersItsRule() {
        assertEquals("Question 3", matchSurveyLogic(logic, linkedSetOf("A", "B"))) // A has no rule
        assertEquals("thank-you", matchSurveyLogic(logic, linkedSetOf("A", "D")))
        // Two rules match: dashboard order wins, not tap order
        assertEquals("Question 3", matchSurveyLogic(logic, linkedSetOf("C", "B")))
        assertEquals(null, matchSurveyLogic(logic, setOf("A")))
        assertEquals(null, matchSurveyLogic(logic, emptySet()))
        assertEquals(null, matchSurveyLogic(null, setOf("A")))
    }
}
