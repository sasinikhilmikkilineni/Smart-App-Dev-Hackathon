package com.example.hackathon.domain.model

data class KnowledgeChunk(
    val id: String,
    val source: String,
    val year: String,
    val title: String,
    val topicTags: List<String>,
    val text: String,
    val metrics: Map<String, String>? = null
)

data class RagQuery(
    val rawQuery: String,
    val extractedTopics: List<String>,
    val targetYear: String? = null
)

data class RagResponse(
    val query: String,
    val context: List<KnowledgeChunk>,
    val generatedAnswer: String,
    val sources: List<String>
)
