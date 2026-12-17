package fr.openmc.core.features.chatanimations.contents.quizz;

import com.j256.ormlite.field.DataType;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import lombok.Getter;

import java.util.UUID;

@Getter
@DatabaseTable(tableName = "quizz_count")
public class DBQuizzCount {

    @DatabaseField(id = true, dataType = DataType.UUID)
    private UUID uuid;
    @DatabaseField(canBeNull = false, defaultValue = "0")
    private int correctAnswers;

    public DBQuizzCount() {
        //
    }

    public DBQuizzCount(UUID uuid) {
        this.uuid = uuid;
        this.correctAnswers = 0;
    }

    public void increaseCount() {
        correctAnswers++;
    }
}
