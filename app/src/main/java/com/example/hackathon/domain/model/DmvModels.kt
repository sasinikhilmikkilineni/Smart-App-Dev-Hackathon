package com.example.hackathon.domain.model

data class HandbookTopic(
    val id: Int,
    val title: String,
    val section: String,
    val page: Int,
    val content: String
)

data class AssistantResult(
    val topic: HandbookTopic,
    val matchedText: String
)
