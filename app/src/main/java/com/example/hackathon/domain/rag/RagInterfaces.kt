package com.example.hackathon.domain.rag

import com.example.hackathon.domain.model.KnowledgeChunk
import com.example.hackathon.domain.model.RagQuery
import com.example.hackathon.domain.model.RagResponse

interface QueryProcessor {
    fun process(rawQuery: String): RagQuery
}

interface Retriever {
    suspend fun retrieve(query: RagQuery): List<KnowledgeChunk>
}

interface PromptBuilder {
    fun buildPrompt(query: RagQuery, chunks: List<KnowledgeChunk>): String
}

interface AnswerGenerator {
    fun generateAnswer(prompt: String, chunks: List<KnowledgeChunk>): String
}

interface RagOrchestrator {
    suspend fun ask(rawQuery: String): RagResponse
}
