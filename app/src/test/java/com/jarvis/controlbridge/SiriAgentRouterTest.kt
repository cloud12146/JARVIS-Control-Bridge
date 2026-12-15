package com.jarvis.controlbridge

import org.junit.Assert.assertEquals
import org.junit.Test

class SiriAgentRouterTest {
    @Test fun routesCommonTasksToSpecialists() {
        assertEquals(SiriAgentRouter.Agent.COMMUNICATION, SiriAgentRouter.route("WhatsApp par message draft karo").agent)
        assertEquals(SiriAgentRouter.Agent.PHONE, SiriAgentRouter.route("open settings").agent)
        assertEquals(SiriAgentRouter.Agent.WORK, SiriAgentRouter.route("GST invoice ka format banao").agent)
        assertEquals(SiriAgentRouter.Agent.RESEARCH, SiriAgentRouter.route("latest RBI rules search karo").agent)
        assertEquals(SiriAgentRouter.Agent.PERSONAL, SiriAgentRouter.route("kal mujhe remind karna").agent)
        assertEquals(SiriAgentRouter.Agent.GENERAL, SiriAgentRouter.route("namaste Siri").agent)
    }
}
