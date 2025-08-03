import com.mongodb.client.*;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Projections;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.util.*;
import java.util.stream.Collectors;

public class MongoHelper {
    private final String uri;
    private final String db;
    private final String dbCollection;
    private MongoCollection<Document> collection;

    public MongoHelper(String uri, String db, String collection) {
        this.uri = uri;
        this.db = db;
        this.dbCollection = collection;
        getCollection();
    }

    public void getCollection() {
        MongoClient mongoClient = MongoClients.create(uri);
        MongoDatabase database = mongoClient.getDatabase(db);
        collection = database.getCollection(dbCollection);
    }

    public String getDocumentStringFieldValue(String blockName, Object blockValue, String fieldName) {
        Object result = getDocumentFieldValue(blockName, blockValue, fieldName, Object.class);
        if (result instanceof ObjectId) {
            return getDocumentFieldValue("_id", result, fieldName, String.class);
        }
        if (result instanceof String) return String.valueOf(result);
        throw new RuntimeException("Не могу привести тип");
    }

    public List getDocumentListFieldValue(String blockName, Object blockValue, String fieldName) {
        Object result = getDocumentFieldValue(blockName, blockValue, fieldName, Object.class);
        if (result instanceof ObjectId) {
            return getDocumentFieldValue("_id", result, fieldName, List.class);
        }
        if (result instanceof List) return (List) result;
        throw new RuntimeException("Не могу привести тип");
    }

    public Map getDocumentMapFieldValue(String blockName, Object blockValue, String fieldName) {
        Object result = getDocumentFieldValue(blockName, blockValue, fieldName, Object.class);
        if (result instanceof ObjectId) {
            return getDocumentFieldValue("_id", result, fieldName, Map.class);
        }
        if (result instanceof Map) return (Map) result;
        throw new RuntimeException("Не могу привести тип");
    }

    public List getDocumentListOfMapsFieldValue(String blockName, Object blockValue, String fieldName) {
        Object result = getDocumentFieldValue(blockName, blockValue, fieldName, Object.class);
        if (result instanceof ObjectId) {
            result = getDocumentFieldValue("_id", result, fieldName, Object.class);
        }
        if (result instanceof List) {
            List<HashMap<String, String>> listOFMaps = new ArrayList<>((List) result);
            return listOFMaps;
        }
        throw new RuntimeException("Не могу привести тип");
    }

    public <T> T getDocumentFieldValue(String blockName, Object blockValue, String fieldName, Class<T> clazz) {
        Bson filter = Filters.and(Filters.eq(blockName, blockValue), Filters.exists(fieldName));
        Bson projectionFields = Projections.fields(Projections.include(fieldName));
        return getValue(fieldName, clazz, filter, projectionFields);
    }

    private <T> T getValue(String fieldName, Class<T> clazz, Bson filter, Bson projectionFields) {
        MongoCursor<Document> cursor = collection.find(filter).projection(projectionFields).iterator();
        try {
            T result;
            if (cursor.hasNext()) {
                result = Objects.requireNonNull(cursor.next()).get(fieldName, clazz);
            } else {
                throw new RuntimeException("Параметр не найден");
            }
            if (cursor.hasNext()) throw new RuntimeException("Найдено более одного параметра");
            return result;
        } catch (ClassCastException ex) {
            throw new RuntimeException("Не могу привести тип");
        }
    }

    public void updateDocumentFieldValue(String blockName, String blockValue, String fieldName, Object value) {
        if (getDocumentFieldValue(blockName, blockValue, "export", Boolean.class)) {
            getDocumentFieldValue(blockName, blockValue, fieldName, Object.class);
            Bson filter = Filters.eq(blockName, blockValue);
            Bson updates = Updates.set(fieldName, value);
            collection.updateOne(filter, updates).getMatchedCount();
        } else throw new RuntimeException("Блок не имеет признака записи");
    }

    public <T> T getDocumentFieldValue(String fieldName, Class<T> clazz) {
        Bson filter = Filters.exists(fieldName);
        Bson projectionFields = Projections.fields(Projections.include(fieldName));
        MongoCursor<Document> cursor = collection.find(filter).projection(projectionFields).iterator();
        try {
            T result;
            if (cursor.hasNext()) {
                result = Objects.requireNonNull(cursor.next()).get(fieldName, clazz);
            } else {
                throw new RuntimeException("Параметр не найден");
            }
            if (cursor.hasNext()) throw new RuntimeException("Найдено более одного параметра");
            return result;
        } catch (ClassCastException ex) {
            throw new RuntimeException("Не могу привести тип");
        }
    }

    public void updateDocumentFieldValue(String fieldName, Object value) {
        getDocumentFieldValue(fieldName, Object.class);
        Bson filter = Filters.exists(fieldName);
        Bson updates = Updates.set(fieldName, value);
        if (collection.findOneAndUpdate(filter, updates) == null)
            throw new RuntimeException("Не удалось выполнить операцию изменения значения");
    }

}
