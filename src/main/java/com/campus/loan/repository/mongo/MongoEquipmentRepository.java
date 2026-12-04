package com.campus.loan.repository.mongo;

import com.campus.loan.domain.Equipment;
import com.campus.loan.domain.EquipmentStatus;
import com.campus.loan.repository.EquipmentRepository;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** MongoDB implementation of {@link EquipmentRepository}; collection "equipment". */
public class MongoEquipmentRepository implements EquipmentRepository {
    private final MongoCollection<Document> collection;

    public MongoEquipmentRepository(MongoDatabase database) {
        this.collection = database.getCollection("equipment");
    }

    @Override
    public void save(Equipment e) {
        Document doc = new Document("_id", e.getId())
                .append("name", e.getName())
                .append("category", e.getCategory())
                .append("status", e.getStatus().name());
        collection.replaceOne(Filters.eq("_id", e.getId()), doc, new ReplaceOptions().upsert(true));
    }

    @Override
    public Optional<Equipment> findById(String id) {
        Document d = collection.find(Filters.eq("_id", id)).first();
        return Optional.ofNullable(d).map(MongoEquipmentRepository::fromDocument);
    }

    @Override
    public List<Equipment> findAll() {
        List<Equipment> result = new ArrayList<>();
        for (Document d : collection.find()) result.add(fromDocument(d));
        return result;
    }

    private static Equipment fromDocument(Document d) {
        return new Equipment(d.getString("_id"), d.getString("name"), d.getString("category"),
                EquipmentStatus.valueOf(d.getString("status")));
    }
}
