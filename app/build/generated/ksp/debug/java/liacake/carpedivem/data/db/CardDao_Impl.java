package liacake.carpedivem.data.db;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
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
import liacake.carpedivem.data.model.BanlistInfo;
import liacake.carpedivem.data.model.CardImage;
import liacake.carpedivem.data.model.CardPrice;
import liacake.carpedivem.data.model.CardSet;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class CardDao_Impl implements CardDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<CachedCardEntity> __insertionAdapterOfCachedCardEntity;

  private final Converters __converters = new Converters();

  private final SharedSQLiteStatement __preparedStmtOfClear;

  public CardDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfCachedCardEntity = new EntityInsertionAdapter<CachedCardEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `cached_cards` (`id`,`name`,`type`,`frameType`,`desc`,`atk`,`def`,`level`,`race`,`attribute`,`archetype`,`cardSets`,`cardImages`,`cardPrices`,`banlistInfo`,`linkVal`,`linkMarkers`,`scale`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CachedCardEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getType());
        statement.bindString(4, entity.getFrameType());
        statement.bindString(5, entity.getDesc());
        if (entity.getAtk() == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.getAtk());
        }
        if (entity.getDef() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getDef());
        }
        if (entity.getLevel() == null) {
          statement.bindNull(8);
        } else {
          statement.bindLong(8, entity.getLevel());
        }
        statement.bindString(9, entity.getRace());
        if (entity.getAttribute() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getAttribute());
        }
        if (entity.getArchetype() == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.getArchetype());
        }
        final String _tmp = __converters.toCardSets(entity.getCardSets());
        if (_tmp == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, _tmp);
        }
        final String _tmp_1 = __converters.toCardImages(entity.getCardImages());
        statement.bindString(13, _tmp_1);
        final String _tmp_2 = __converters.toCardPrices(entity.getCardPrices());
        if (_tmp_2 == null) {
          statement.bindNull(14);
        } else {
          statement.bindString(14, _tmp_2);
        }
        final String _tmp_3 = __converters.toBanlistInfo(entity.getBanlistInfo());
        if (_tmp_3 == null) {
          statement.bindNull(15);
        } else {
          statement.bindString(15, _tmp_3);
        }
        if (entity.getLinkVal() == null) {
          statement.bindNull(16);
        } else {
          statement.bindLong(16, entity.getLinkVal());
        }
        final String _tmp_4;
        if (entity.getLinkMarkers() == null) {
          _tmp_4 = null;
        } else {
          _tmp_4 = __converters.toStringList(entity.getLinkMarkers());
        }
        if (_tmp_4 == null) {
          statement.bindNull(17);
        } else {
          statement.bindString(17, _tmp_4);
        }
        if (entity.getScale() == null) {
          statement.bindNull(18);
        } else {
          statement.bindLong(18, entity.getScale());
        }
      }
    };
    this.__preparedStmtOfClear = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM cached_cards";
        return _query;
      }
    };
  }

  @Override
  public Object insertAll(final List<CachedCardEntity> cards,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfCachedCardEntity.insert(cards);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object clear(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClear.acquire();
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
          __preparedStmtOfClear.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<CachedCardEntity>> searchCards(final String query, final String type,
      final String race, final String attribute, final Integer level, final int limit,
      final int offset) {
    final String _sql = "\n"
            + "        SELECT * FROM cached_cards \n"
            + "        WHERE name LIKE '%' || ? || '%'\n"
            + "        AND (? IS NULL OR type = ?)\n"
            + "        AND (? IS NULL OR race = ?)\n"
            + "        AND (? IS NULL OR attribute = ?)\n"
            + "        AND (? IS NULL OR level = ?)\n"
            + "        ORDER BY name ASC LIMIT ? OFFSET ?\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 11);
    int _argIndex = 1;
    _statement.bindString(_argIndex, query);
    _argIndex = 2;
    if (type == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, type);
    }
    _argIndex = 3;
    if (type == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, type);
    }
    _argIndex = 4;
    if (race == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, race);
    }
    _argIndex = 5;
    if (race == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, race);
    }
    _argIndex = 6;
    if (attribute == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, attribute);
    }
    _argIndex = 7;
    if (attribute == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, attribute);
    }
    _argIndex = 8;
    if (level == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindLong(_argIndex, level);
    }
    _argIndex = 9;
    if (level == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindLong(_argIndex, level);
    }
    _argIndex = 10;
    _statement.bindLong(_argIndex, limit);
    _argIndex = 11;
    _statement.bindLong(_argIndex, offset);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"cached_cards"}, new Callable<List<CachedCardEntity>>() {
      @Override
      @NonNull
      public List<CachedCardEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfFrameType = CursorUtil.getColumnIndexOrThrow(_cursor, "frameType");
          final int _cursorIndexOfDesc = CursorUtil.getColumnIndexOrThrow(_cursor, "desc");
          final int _cursorIndexOfAtk = CursorUtil.getColumnIndexOrThrow(_cursor, "atk");
          final int _cursorIndexOfDef = CursorUtil.getColumnIndexOrThrow(_cursor, "def");
          final int _cursorIndexOfLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "level");
          final int _cursorIndexOfRace = CursorUtil.getColumnIndexOrThrow(_cursor, "race");
          final int _cursorIndexOfAttribute = CursorUtil.getColumnIndexOrThrow(_cursor, "attribute");
          final int _cursorIndexOfArchetype = CursorUtil.getColumnIndexOrThrow(_cursor, "archetype");
          final int _cursorIndexOfCardSets = CursorUtil.getColumnIndexOrThrow(_cursor, "cardSets");
          final int _cursorIndexOfCardImages = CursorUtil.getColumnIndexOrThrow(_cursor, "cardImages");
          final int _cursorIndexOfCardPrices = CursorUtil.getColumnIndexOrThrow(_cursor, "cardPrices");
          final int _cursorIndexOfBanlistInfo = CursorUtil.getColumnIndexOrThrow(_cursor, "banlistInfo");
          final int _cursorIndexOfLinkVal = CursorUtil.getColumnIndexOrThrow(_cursor, "linkVal");
          final int _cursorIndexOfLinkMarkers = CursorUtil.getColumnIndexOrThrow(_cursor, "linkMarkers");
          final int _cursorIndexOfScale = CursorUtil.getColumnIndexOrThrow(_cursor, "scale");
          final List<CachedCardEntity> _result = new ArrayList<CachedCardEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CachedCardEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final String _tmpFrameType;
            _tmpFrameType = _cursor.getString(_cursorIndexOfFrameType);
            final String _tmpDesc;
            _tmpDesc = _cursor.getString(_cursorIndexOfDesc);
            final Integer _tmpAtk;
            if (_cursor.isNull(_cursorIndexOfAtk)) {
              _tmpAtk = null;
            } else {
              _tmpAtk = _cursor.getInt(_cursorIndexOfAtk);
            }
            final Integer _tmpDef;
            if (_cursor.isNull(_cursorIndexOfDef)) {
              _tmpDef = null;
            } else {
              _tmpDef = _cursor.getInt(_cursorIndexOfDef);
            }
            final Integer _tmpLevel;
            if (_cursor.isNull(_cursorIndexOfLevel)) {
              _tmpLevel = null;
            } else {
              _tmpLevel = _cursor.getInt(_cursorIndexOfLevel);
            }
            final String _tmpRace;
            _tmpRace = _cursor.getString(_cursorIndexOfRace);
            final String _tmpAttribute;
            if (_cursor.isNull(_cursorIndexOfAttribute)) {
              _tmpAttribute = null;
            } else {
              _tmpAttribute = _cursor.getString(_cursorIndexOfAttribute);
            }
            final String _tmpArchetype;
            if (_cursor.isNull(_cursorIndexOfArchetype)) {
              _tmpArchetype = null;
            } else {
              _tmpArchetype = _cursor.getString(_cursorIndexOfArchetype);
            }
            final List<CardSet> _tmpCardSets;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfCardSets)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfCardSets);
            }
            _tmpCardSets = __converters.fromCardSets(_tmp);
            final List<CardImage> _tmpCardImages;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfCardImages);
            _tmpCardImages = __converters.fromCardImages(_tmp_1);
            final List<CardPrice> _tmpCardPrices;
            final String _tmp_2;
            if (_cursor.isNull(_cursorIndexOfCardPrices)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getString(_cursorIndexOfCardPrices);
            }
            _tmpCardPrices = __converters.fromCardPrices(_tmp_2);
            final BanlistInfo _tmpBanlistInfo;
            final String _tmp_3;
            if (_cursor.isNull(_cursorIndexOfBanlistInfo)) {
              _tmp_3 = null;
            } else {
              _tmp_3 = _cursor.getString(_cursorIndexOfBanlistInfo);
            }
            _tmpBanlistInfo = __converters.fromBanlistInfo(_tmp_3);
            final Integer _tmpLinkVal;
            if (_cursor.isNull(_cursorIndexOfLinkVal)) {
              _tmpLinkVal = null;
            } else {
              _tmpLinkVal = _cursor.getInt(_cursorIndexOfLinkVal);
            }
            final List<String> _tmpLinkMarkers;
            final String _tmp_4;
            if (_cursor.isNull(_cursorIndexOfLinkMarkers)) {
              _tmp_4 = null;
            } else {
              _tmp_4 = _cursor.getString(_cursorIndexOfLinkMarkers);
            }
            if (_tmp_4 == null) {
              _tmpLinkMarkers = null;
            } else {
              _tmpLinkMarkers = __converters.fromStringList(_tmp_4);
            }
            final Integer _tmpScale;
            if (_cursor.isNull(_cursorIndexOfScale)) {
              _tmpScale = null;
            } else {
              _tmpScale = _cursor.getInt(_cursorIndexOfScale);
            }
            _item = new CachedCardEntity(_tmpId,_tmpName,_tmpType,_tmpFrameType,_tmpDesc,_tmpAtk,_tmpDef,_tmpLevel,_tmpRace,_tmpAttribute,_tmpArchetype,_tmpCardSets,_tmpCardImages,_tmpCardPrices,_tmpBanlistInfo,_tmpLinkVal,_tmpLinkMarkers,_tmpScale);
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

  @Override
  public Object getCardById(final long id,
      final Continuation<? super CachedCardEntity> $completion) {
    final String _sql = "SELECT * FROM cached_cards WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<CachedCardEntity>() {
      @Override
      @Nullable
      public CachedCardEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfFrameType = CursorUtil.getColumnIndexOrThrow(_cursor, "frameType");
          final int _cursorIndexOfDesc = CursorUtil.getColumnIndexOrThrow(_cursor, "desc");
          final int _cursorIndexOfAtk = CursorUtil.getColumnIndexOrThrow(_cursor, "atk");
          final int _cursorIndexOfDef = CursorUtil.getColumnIndexOrThrow(_cursor, "def");
          final int _cursorIndexOfLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "level");
          final int _cursorIndexOfRace = CursorUtil.getColumnIndexOrThrow(_cursor, "race");
          final int _cursorIndexOfAttribute = CursorUtil.getColumnIndexOrThrow(_cursor, "attribute");
          final int _cursorIndexOfArchetype = CursorUtil.getColumnIndexOrThrow(_cursor, "archetype");
          final int _cursorIndexOfCardSets = CursorUtil.getColumnIndexOrThrow(_cursor, "cardSets");
          final int _cursorIndexOfCardImages = CursorUtil.getColumnIndexOrThrow(_cursor, "cardImages");
          final int _cursorIndexOfCardPrices = CursorUtil.getColumnIndexOrThrow(_cursor, "cardPrices");
          final int _cursorIndexOfBanlistInfo = CursorUtil.getColumnIndexOrThrow(_cursor, "banlistInfo");
          final int _cursorIndexOfLinkVal = CursorUtil.getColumnIndexOrThrow(_cursor, "linkVal");
          final int _cursorIndexOfLinkMarkers = CursorUtil.getColumnIndexOrThrow(_cursor, "linkMarkers");
          final int _cursorIndexOfScale = CursorUtil.getColumnIndexOrThrow(_cursor, "scale");
          final CachedCardEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final String _tmpFrameType;
            _tmpFrameType = _cursor.getString(_cursorIndexOfFrameType);
            final String _tmpDesc;
            _tmpDesc = _cursor.getString(_cursorIndexOfDesc);
            final Integer _tmpAtk;
            if (_cursor.isNull(_cursorIndexOfAtk)) {
              _tmpAtk = null;
            } else {
              _tmpAtk = _cursor.getInt(_cursorIndexOfAtk);
            }
            final Integer _tmpDef;
            if (_cursor.isNull(_cursorIndexOfDef)) {
              _tmpDef = null;
            } else {
              _tmpDef = _cursor.getInt(_cursorIndexOfDef);
            }
            final Integer _tmpLevel;
            if (_cursor.isNull(_cursorIndexOfLevel)) {
              _tmpLevel = null;
            } else {
              _tmpLevel = _cursor.getInt(_cursorIndexOfLevel);
            }
            final String _tmpRace;
            _tmpRace = _cursor.getString(_cursorIndexOfRace);
            final String _tmpAttribute;
            if (_cursor.isNull(_cursorIndexOfAttribute)) {
              _tmpAttribute = null;
            } else {
              _tmpAttribute = _cursor.getString(_cursorIndexOfAttribute);
            }
            final String _tmpArchetype;
            if (_cursor.isNull(_cursorIndexOfArchetype)) {
              _tmpArchetype = null;
            } else {
              _tmpArchetype = _cursor.getString(_cursorIndexOfArchetype);
            }
            final List<CardSet> _tmpCardSets;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfCardSets)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfCardSets);
            }
            _tmpCardSets = __converters.fromCardSets(_tmp);
            final List<CardImage> _tmpCardImages;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfCardImages);
            _tmpCardImages = __converters.fromCardImages(_tmp_1);
            final List<CardPrice> _tmpCardPrices;
            final String _tmp_2;
            if (_cursor.isNull(_cursorIndexOfCardPrices)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getString(_cursorIndexOfCardPrices);
            }
            _tmpCardPrices = __converters.fromCardPrices(_tmp_2);
            final BanlistInfo _tmpBanlistInfo;
            final String _tmp_3;
            if (_cursor.isNull(_cursorIndexOfBanlistInfo)) {
              _tmp_3 = null;
            } else {
              _tmp_3 = _cursor.getString(_cursorIndexOfBanlistInfo);
            }
            _tmpBanlistInfo = __converters.fromBanlistInfo(_tmp_3);
            final Integer _tmpLinkVal;
            if (_cursor.isNull(_cursorIndexOfLinkVal)) {
              _tmpLinkVal = null;
            } else {
              _tmpLinkVal = _cursor.getInt(_cursorIndexOfLinkVal);
            }
            final List<String> _tmpLinkMarkers;
            final String _tmp_4;
            if (_cursor.isNull(_cursorIndexOfLinkMarkers)) {
              _tmp_4 = null;
            } else {
              _tmp_4 = _cursor.getString(_cursorIndexOfLinkMarkers);
            }
            if (_tmp_4 == null) {
              _tmpLinkMarkers = null;
            } else {
              _tmpLinkMarkers = __converters.fromStringList(_tmp_4);
            }
            final Integer _tmpScale;
            if (_cursor.isNull(_cursorIndexOfScale)) {
              _tmpScale = null;
            } else {
              _tmpScale = _cursor.getInt(_cursorIndexOfScale);
            }
            _result = new CachedCardEntity(_tmpId,_tmpName,_tmpType,_tmpFrameType,_tmpDesc,_tmpAtk,_tmpDef,_tmpLevel,_tmpRace,_tmpAttribute,_tmpArchetype,_tmpCardSets,_tmpCardImages,_tmpCardPrices,_tmpBanlistInfo,_tmpLinkVal,_tmpLinkMarkers,_tmpScale);
          } else {
            _result = null;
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
  public Object count(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM cached_cards";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
