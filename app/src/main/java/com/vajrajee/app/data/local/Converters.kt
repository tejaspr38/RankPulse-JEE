package com.vajrajee.app.data.local

import androidx.room.TypeConverter
import com.vajrajee.app.domain.model.BacklogStatus
import com.vajrajee.app.domain.model.Priority
import com.vajrajee.app.domain.model.Subject
import com.vajrajee.app.domain.model.TaskType

class Converters {
    @TypeConverter fun fromSubject(value: Subject): String = value.name
    @TypeConverter fun toSubject(value: String): Subject = Subject.valueOf(value)

    @TypeConverter fun fromTaskType(value: TaskType): String = value.name
    @TypeConverter fun toTaskType(value: String): TaskType = TaskType.valueOf(value)

    @TypeConverter fun fromPriority(value: Priority): String = value.name
    @TypeConverter fun toPriority(value: String): Priority = Priority.valueOf(value)

    @TypeConverter fun fromBacklogStatus(value: BacklogStatus): String = value.name
    @TypeConverter fun toBacklogStatus(value: String): BacklogStatus = BacklogStatus.valueOf(value)
}
