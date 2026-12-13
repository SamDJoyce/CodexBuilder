
package codexbuilder.repository;

import java.util.List;
import java.util.Optional;

import codexbuilder.model.ModelDescription;

public interface ModelRepository {

    /**
     * Retrieve all Models from the database.
     *
     * @return a list of all Models
     */
    List<ModelDescription> findAll();

    /**
     * Retrieve a Model by its ID.
     *
     * @param id Model ID
     * @return the matching Model, or an empty Optional
     */
    Optional<ModelDescription> findById(Long id);

    /**
     * Save a new or existing Model.
     *
     * @param model Model to save
     * @return the persisted Model
     */
    ModelDescription save(ModelDescription model);

    /**
     * Delete a Model from the database.
     *
     * @param model Model to delete
     */
    void delete(ModelDescription model);
    
    /**
     * Find all Units that reference a Model.
     *
     * @param modelId ID of the Model being checked
     * @return descriptions of Units using the Model
     */
    List<String> findUsageDescriptions(Long modelId);
}
