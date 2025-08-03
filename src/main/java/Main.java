import org.bson.types.ObjectId;

import java.util.List;
import java.util.Map;

import static java.util.UUID.randomUUID;

public class Main {

    public static void main(String[] args) {
        MongoHelper mongoHelper;

//        mongoHelper = new MongoHelper("mongodb://root:pass@localhost:27017/", "td", "suite_123457");
//        System.out.println(mongoHelper.getDocumentFieldValue("rc", String.class));
//        System.out.println(mongoHelper.getDocumentFieldValue( "materials", List.class));
//        System.out.println(mongoHelper.getDocumentFieldValue( "map_params", Map.class));
//
//        mongoHelper.updateDocumentFieldValue( "param1_exp", randomUUID().toString());
//        System.out.println(mongoHelper.getDocumentFieldValue("param1_exp", String.class));



        mongoHelper = new MongoHelper("mongodb://root:pass@localhost:27017/", "td", "suite_123456");

        System.out.println(mongoHelper.getDocumentStringFieldValue("block", "transaction1", "rc"));
        System.out.println(mongoHelper.getDocumentMapFieldValue("block", "transaction1", "map_params"));
        System.out.println(mongoHelper.getDocumentListFieldValue("block", "transaction1", "materials"));
        System.out.println(mongoHelper.getDocumentStringFieldValue("block", "transaction1", "shop"));

        mongoHelper.updateDocumentFieldValue("block", "transaction2", "param", randomUUID().toString());
        System.out.println(mongoHelper.getDocumentStringFieldValue("block", "transaction2", "param"));

        mongoHelper.updateDocumentFieldValue("block", "transaction2", "param1", List.of(
                Map.of("param1", "value1", "param2", "value2"),
                Map.of("param1", "value1", "param2", "value2")));
        System.out.println(mongoHelper.getDocumentListOfMapsFieldValue("block", "transaction2", "param1"));
    }
}
