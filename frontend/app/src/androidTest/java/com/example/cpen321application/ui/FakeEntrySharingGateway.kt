package com.example.cpen321application.ui

import com.example.cpen321application.*
import java.io.IOException

internal class FakeEntrySharingGateway(private val available: List<ExpenseGroup>, var allocation: PersonalShare) : EntrySharingGateway {
    val calls = mutableListOf<String>()
    var failNextGroup: String? = null
    var expired = false
    var failMark = false
    val marked = mutableListOf<String>()
    override fun groups(token: String) = available
    override fun share(session: Session, group: ExpenseGroup, record: LedgerRecord): Boolean {
        if (failNextGroup == group.id) { failNextGroup = null; throw IOException("Temporary failure") }
        synchronized(calls) { calls.add("${group.id}/${record.id}") }
        return true
    }
    override fun personalShare(session: Session, groupId: String, expenseId: String): PersonalShare {
        if (expired) throw ApiException(401, "Expired")
        return allocation
    }
    override fun markImported(session: Session, groupId: String, expenseId: String) {
        if (failMark) throw IOException("Temporary failure")
        synchronized(marked) { marked.add("$groupId/$expenseId") }
    }
}
