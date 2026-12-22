package com.jenniffermartinsf.bryqo.core.data.repository

import com.jenniffermartinsf.bryqo.core.data.content.ContentFile
import com.jenniffermartinsf.bryqo.core.data.content.ContentLocalDataSource
import com.jenniffermartinsf.bryqo.core.data.content.ContentRemoteDataSource
import com.jenniffermartinsf.bryqo.core.data.content.QuestionMapping
import com.jenniffermartinsf.bryqo.core.data.content.QuestionsDto
import com.jenniffermartinsf.bryqo.core.data.content.VersionedContent
import com.jenniffermartinsf.bryqo.core.data.di.BryqoDispatchers
import com.jenniffermartinsf.bryqo.core.data.di.Dispatcher
import com.jenniffermartinsf.bryqo.domain.practice.PracticeQuestion
import com.jenniffermartinsf.bryqo.domain.repository.ContentRefreshResult
import com.jenniffermartinsf.bryqo.domain.repository.QuestionRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

/** As perguntas do `exercises.json`, com as regras de atualização do [VersionedContent]. */
@Singleton
class OfflineFirstQuestionRepository @Inject constructor(
    local: ContentLocalDataSource,
    remote: ContentRemoteDataSource,
    json: Json,
    @Dispatcher(BryqoDispatchers.IO) ioDispatcher: CoroutineDispatcher,
) : QuestionRepository {
    private val file = VersionedContent(ContentFile.QUESTIONS, local, remote, ioDispatcher) { text ->
        QuestionMapping.map(json.decodeFromString<QuestionsDto>(text))
    }

    override val questions: Flow<List<PracticeQuestion>> = file.content.map { it.questions }

    override suspend fun refresh(): ContentRefreshResult = file.refresh()
}
