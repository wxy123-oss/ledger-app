package com.example.ledger.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.example.ledger.data.local.entity.NotificationRuleEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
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
public final class NotificationRuleDao_Impl implements NotificationRuleDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<NotificationRuleEntity> __insertionAdapterOfNotificationRuleEntity;

  private final EntityDeletionOrUpdateAdapter<NotificationRuleEntity> __deletionAdapterOfNotificationRuleEntity;

  private final EntityDeletionOrUpdateAdapter<NotificationRuleEntity> __updateAdapterOfNotificationRuleEntity;

  public NotificationRuleDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfNotificationRuleEntity = new EntityInsertionAdapter<NotificationRuleEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `notification_rules` (`id`,`appPackage`,`appName`,`matchPattern`,`amountGroup`,`categoryId`,`typeGroup`,`priority`,`isEnabled`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final NotificationRuleEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getAppPackage());
        statement.bindString(3, entity.getAppName());
        statement.bindString(4, entity.getMatchPattern());
        statement.bindLong(5, entity.getAmountGroup());
        if (entity.getCategoryId() == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.getCategoryId());
        }
        if (entity.getTypeGroup() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getTypeGroup());
        }
        statement.bindLong(8, entity.getPriority());
        final int _tmp = entity.isEnabled() ? 1 : 0;
        statement.bindLong(9, _tmp);
      }
    };
    this.__deletionAdapterOfNotificationRuleEntity = new EntityDeletionOrUpdateAdapter<NotificationRuleEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `notification_rules` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final NotificationRuleEntity entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfNotificationRuleEntity = new EntityDeletionOrUpdateAdapter<NotificationRuleEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `notification_rules` SET `id` = ?,`appPackage` = ?,`appName` = ?,`matchPattern` = ?,`amountGroup` = ?,`categoryId` = ?,`typeGroup` = ?,`priority` = ?,`isEnabled` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final NotificationRuleEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getAppPackage());
        statement.bindString(3, entity.getAppName());
        statement.bindString(4, entity.getMatchPattern());
        statement.bindLong(5, entity.getAmountGroup());
        if (entity.getCategoryId() == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.getCategoryId());
        }
        if (entity.getTypeGroup() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getTypeGroup());
        }
        statement.bindLong(8, entity.getPriority());
        final int _tmp = entity.isEnabled() ? 1 : 0;
        statement.bindLong(9, _tmp);
        statement.bindLong(10, entity.getId());
      }
    };
  }

  @Override
  public Object insertAll(final List<NotificationRuleEntity> rules,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfNotificationRuleEntity.insert(rules);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insert(final NotificationRuleEntity rule,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfNotificationRuleEntity.insertAndReturnId(rule);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final NotificationRuleEntity rule,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfNotificationRuleEntity.handle(rule);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final NotificationRuleEntity rule,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfNotificationRuleEntity.handle(rule);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object getEnabled(final Continuation<? super List<NotificationRuleEntity>> $completion) {
    final String _sql = "SELECT * FROM notification_rules WHERE isEnabled = 1 ORDER BY priority DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<NotificationRuleEntity>>() {
      @Override
      @NonNull
      public List<NotificationRuleEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfAppPackage = CursorUtil.getColumnIndexOrThrow(_cursor, "appPackage");
          final int _cursorIndexOfAppName = CursorUtil.getColumnIndexOrThrow(_cursor, "appName");
          final int _cursorIndexOfMatchPattern = CursorUtil.getColumnIndexOrThrow(_cursor, "matchPattern");
          final int _cursorIndexOfAmountGroup = CursorUtil.getColumnIndexOrThrow(_cursor, "amountGroup");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryId");
          final int _cursorIndexOfTypeGroup = CursorUtil.getColumnIndexOrThrow(_cursor, "typeGroup");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfIsEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "isEnabled");
          final List<NotificationRuleEntity> _result = new ArrayList<NotificationRuleEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final NotificationRuleEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpAppPackage;
            _tmpAppPackage = _cursor.getString(_cursorIndexOfAppPackage);
            final String _tmpAppName;
            _tmpAppName = _cursor.getString(_cursorIndexOfAppName);
            final String _tmpMatchPattern;
            _tmpMatchPattern = _cursor.getString(_cursorIndexOfMatchPattern);
            final int _tmpAmountGroup;
            _tmpAmountGroup = _cursor.getInt(_cursorIndexOfAmountGroup);
            final Long _tmpCategoryId;
            if (_cursor.isNull(_cursorIndexOfCategoryId)) {
              _tmpCategoryId = null;
            } else {
              _tmpCategoryId = _cursor.getLong(_cursorIndexOfCategoryId);
            }
            final Integer _tmpTypeGroup;
            if (_cursor.isNull(_cursorIndexOfTypeGroup)) {
              _tmpTypeGroup = null;
            } else {
              _tmpTypeGroup = _cursor.getInt(_cursorIndexOfTypeGroup);
            }
            final int _tmpPriority;
            _tmpPriority = _cursor.getInt(_cursorIndexOfPriority);
            final boolean _tmpIsEnabled;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsEnabled);
            _tmpIsEnabled = _tmp != 0;
            _item = new NotificationRuleEntity(_tmpId,_tmpAppPackage,_tmpAppName,_tmpMatchPattern,_tmpAmountGroup,_tmpCategoryId,_tmpTypeGroup,_tmpPriority,_tmpIsEnabled);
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
  public Flow<List<NotificationRuleEntity>> getAll() {
    final String _sql = "SELECT * FROM notification_rules ORDER BY priority DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"notification_rules"}, new Callable<List<NotificationRuleEntity>>() {
      @Override
      @NonNull
      public List<NotificationRuleEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfAppPackage = CursorUtil.getColumnIndexOrThrow(_cursor, "appPackage");
          final int _cursorIndexOfAppName = CursorUtil.getColumnIndexOrThrow(_cursor, "appName");
          final int _cursorIndexOfMatchPattern = CursorUtil.getColumnIndexOrThrow(_cursor, "matchPattern");
          final int _cursorIndexOfAmountGroup = CursorUtil.getColumnIndexOrThrow(_cursor, "amountGroup");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryId");
          final int _cursorIndexOfTypeGroup = CursorUtil.getColumnIndexOrThrow(_cursor, "typeGroup");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfIsEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "isEnabled");
          final List<NotificationRuleEntity> _result = new ArrayList<NotificationRuleEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final NotificationRuleEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpAppPackage;
            _tmpAppPackage = _cursor.getString(_cursorIndexOfAppPackage);
            final String _tmpAppName;
            _tmpAppName = _cursor.getString(_cursorIndexOfAppName);
            final String _tmpMatchPattern;
            _tmpMatchPattern = _cursor.getString(_cursorIndexOfMatchPattern);
            final int _tmpAmountGroup;
            _tmpAmountGroup = _cursor.getInt(_cursorIndexOfAmountGroup);
            final Long _tmpCategoryId;
            if (_cursor.isNull(_cursorIndexOfCategoryId)) {
              _tmpCategoryId = null;
            } else {
              _tmpCategoryId = _cursor.getLong(_cursorIndexOfCategoryId);
            }
            final Integer _tmpTypeGroup;
            if (_cursor.isNull(_cursorIndexOfTypeGroup)) {
              _tmpTypeGroup = null;
            } else {
              _tmpTypeGroup = _cursor.getInt(_cursorIndexOfTypeGroup);
            }
            final int _tmpPriority;
            _tmpPriority = _cursor.getInt(_cursorIndexOfPriority);
            final boolean _tmpIsEnabled;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsEnabled);
            _tmpIsEnabled = _tmp != 0;
            _item = new NotificationRuleEntity(_tmpId,_tmpAppPackage,_tmpAppName,_tmpMatchPattern,_tmpAmountGroup,_tmpCategoryId,_tmpTypeGroup,_tmpPriority,_tmpIsEnabled);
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
