package hr.java.fx.utils;

import hr.java.fx.company.model.CompanyChange;
import hr.java.fx.company.model.GrievanceChange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.List;

/**
 * Utility class for serializing changes related to grievances and company data.
 * This class provides methods to save objects as binary serialized data into files.
 */
public class SerializationUtils {

    private static final Logger logger = LoggerFactory.getLogger(SerializationUtils.class);
    private static final String GRIEVANCE_CHANGES_SERIALIZATION_FILE_NAME = "dat/serialized_grievance_changes.bin";
    private static final String COMPANY_CHANGES_SERIALIZATION_FILE_NAME = "dat/serialized_company_changes.bin";

    /**
     * Serializes the list of grievance changes into a binary file.
     * The file is written to the path defined by {@code GRIEVANCE_CHANGES_SERIALIZATION_FILE_NAME}.
     * Logs any errors that occur during the serialization process.
     *
     * @param changes The list of {@link GrievanceChange} objects to be serialized.
     */
    public static void serializeGrievanceChanges(List<GrievanceChange> changes) {
        try(ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(GRIEVANCE_CHANGES_SERIALIZATION_FILE_NAME))) {
            oos.writeObject(changes);
        } catch (IOException e) {
            logger.error("Serialization of grievance changes error!", e);
        }
    }

    /**
     * Serializes the list of company changes into a binary file.
     * The file is written to the path defined by {@code COMPANY_CHANGES_SERIALIZATION_FILE_NAME}.
     * Logs any errors that occur during the serialization process.
     *
     * @param changes The list of {@link CompanyChange} objects to be serialized.
     */
    public static void serializeCompanyChanges(List<CompanyChange> changes) {
        try(ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(COMPANY_CHANGES_SERIALIZATION_FILE_NAME))) {
            oos.writeObject(changes);
        } catch (IOException e) {
            logger.error("Serialization of company changes error!", e);
        }
    }

    private SerializationUtils() {}
}
