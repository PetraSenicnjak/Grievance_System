package hr.java.fx.utils;

import hr.java.fx.company.model.CompanyChange;
import hr.java.fx.company.model.GrievanceChange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for deserializing changes related to grievances and company data.
 * This class provides methods to retrieve previously serialized data from binary files.
 * It ensures safe deserialization and proper logging of any issues during file operations.
 */
public class DeserializationUtils {

    private static final Logger logger = LoggerFactory.getLogger(DeserializationUtils.class);
    private static final String GRIEVANCE_CHANGES_SERIALIZATION_FILE_NAME = "dat/serialized_grievance_changes.bin";
    private static final String COMPANY_CHANGES_SERIALIZATION_FILE_NAME = "dat/serialized_company_changes.bin";

    /**
     * Deserializes a list of grievance changes from a binary file.
     * If the file does not exist or is empty, returns an empty list.
     * Logs errors or warnings in case of exceptions during the deserialization process.
     *
     * @return A list of {@link GrievanceChange} objects deserialized from the file, or an empty list
     * if deserialization fails.
     */
    public static List<GrievanceChange> deserializeGrievanceChanges() {
        File file = new File(GRIEVANCE_CHANGES_SERIALIZATION_FILE_NAME);

        if(!file.exists() || file.length() == 0) {
            logger.warn("Grievance changes file does not exist or is empty!");
            return new ArrayList<>();
        }
        List<GrievanceChange> grievanceChanges = new ArrayList<>();
        try(ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            grievanceChanges = (List<GrievanceChange>) ois.readObject();
        } catch (EOFException e) {
            logger.error("Grievance changes file is empty or corrupted!", e);
        } catch (IOException | ClassNotFoundException e) {
            logger.error("Deserialization of grievance changes error!", e);
        }
        return grievanceChanges;
    }

    /**
     * Deserializes a list of company changes from a binary file.
     * If the file does not exist or is empty, returns an empty list.
     * Logs errors or warnings in case of exceptions during the deserialization process.
     *
     * @return A list of {@link CompanyChange} objects deserialized from the file, or an empty list
     * if deserialization fails.
     */
    public static List<CompanyChange> deserializeCompanyChanges() {
        File file = new File(COMPANY_CHANGES_SERIALIZATION_FILE_NAME);

        if (!file.exists() || file.length() == 0) {
            logger.warn("Company changes file does not exist or is empty!");
            return new ArrayList<>();
        }

        List<CompanyChange> companyChanges = new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            companyChanges = (List<CompanyChange>) ois.readObject();
        } catch (EOFException e) {
            logger.error("Company changes file is empty or corrupted!", e);
        } catch (IOException | ClassNotFoundException e) {
            logger.error("Deserialization of company changes error!", e);
        }
        return companyChanges;
    }

    private DeserializationUtils() {}
}
