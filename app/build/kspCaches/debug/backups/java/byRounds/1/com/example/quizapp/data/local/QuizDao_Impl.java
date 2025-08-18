package com.example.quizapp.data.local;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.example.quizapp.data.repository.Perguntas;
import com.example.quizapp.data.repository.UserScore;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class QuizDao_Impl implements QuizDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Perguntas> __insertionAdapterOfPerguntas;

  private final Converters __converters = new Converters();

  private final EntityInsertionAdapter<UserScore> __insertionAdapterOfUserScore;

  private final SharedSQLiteStatement __preparedStmtOfClearQuestions;

  public QuizDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfPerguntas = new EntityInsertionAdapter<Perguntas>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `questions` (`id`,`pergunta`,`opcoes`,`respostaCorreta`) VALUES (?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Perguntas entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getPergunta());
        final String _tmp = __converters.fromList(entity.getOpcoes());
        statement.bindString(3, _tmp);
        statement.bindString(4, entity.getRespostaCorreta());
      }
    };
    this.__insertionAdapterOfUserScore = new EntityInsertionAdapter<UserScore>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `quiz_history` (`id`,`userId`,`score`,`timestamp`,`userEmail`) VALUES (nullif(?, 0),?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final UserScore entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getUserId());
        statement.bindLong(3, entity.getScore());
        statement.bindLong(4, entity.getTimestamp());
        if (entity.getUserEmail() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getUserEmail());
        }
      }
    };
    this.__preparedStmtOfClearQuestions = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM questions";
        return _query;
      }
    };
  }

  @Override
  public Object insertQuestions(final List<Perguntas> questions,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfPerguntas.insert(questions);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertScore(final UserScore score, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfUserScore.insert(score);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object clearQuestions(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearQuestions.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearQuestions.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object getAllQuestions(final Continuation<? super List<Perguntas>> $completion) {
    final String _sql = "SELECT * FROM questions";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Perguntas>>() {
      @Override
      @NonNull
      public List<Perguntas> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfPergunta = CursorUtil.getColumnIndexOrThrow(_cursor, "pergunta");
          final int _cursorIndexOfOpcoes = CursorUtil.getColumnIndexOrThrow(_cursor, "opcoes");
          final int _cursorIndexOfRespostaCorreta = CursorUtil.getColumnIndexOrThrow(_cursor, "respostaCorreta");
          final List<Perguntas> _result = new ArrayList<Perguntas>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Perguntas _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpPergunta;
            _tmpPergunta = _cursor.getString(_cursorIndexOfPergunta);
            final List<String> _tmpOpcoes;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfOpcoes);
            _tmpOpcoes = __converters.fromString(_tmp);
            final String _tmpRespostaCorreta;
            _tmpRespostaCorreta = _cursor.getString(_cursorIndexOfRespostaCorreta);
            _item = new Perguntas(_tmpId,_tmpPergunta,_tmpOpcoes,_tmpRespostaCorreta);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<UserScore>> getHistoryForUser(final String userId) {
    final String _sql = "SELECT * FROM quiz_history WHERE userId = ? ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, userId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"quiz_history"}, new Callable<List<UserScore>>() {
      @Override
      @NonNull
      public List<UserScore> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
          final int _cursorIndexOfScore = CursorUtil.getColumnIndexOrThrow(_cursor, "score");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfUserEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "userEmail");
          final List<UserScore> _result = new ArrayList<UserScore>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final UserScore _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpUserId;
            _tmpUserId = _cursor.getString(_cursorIndexOfUserId);
            final int _tmpScore;
            _tmpScore = _cursor.getInt(_cursorIndexOfScore);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpUserEmail;
            if (_cursor.isNull(_cursorIndexOfUserEmail)) {
              _tmpUserEmail = null;
            } else {
              _tmpUserEmail = _cursor.getString(_cursorIndexOfUserEmail);
            }
            _item = new UserScore(_tmpId,_tmpUserId,_tmpScore,_tmpTimestamp,_tmpUserEmail);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
