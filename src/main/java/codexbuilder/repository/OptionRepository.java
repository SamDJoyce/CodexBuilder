package codexbuilder.repository;

import java.util.List;

import codexbuilder.model.options.OptionChoice;

public interface OptionRepository {
	
	/**
	 * Retrieve all OptionChoices from the DB
	 * 
	 * @return	a list of all OptionChoices in the DB
	 */
	List<OptionChoice> findAll();
	
	/**
	 * Retrieve an OptionChoice by its ID
	 * 
	 * @param id	OptionChoice ID
	 * @return		the corresponding OptionChoice
	 */
	OptionChoice findById(Long id);
	
	/**
	 * Save an OptionChoice
	 * 
	 * @param option	the OptionChoice to be saved
	 * @return			the Optionchoice as saved in the DB
	 */
	OptionChoice save(OptionChoice option);
	
	/**
	 * Delete an OptionChoice from the DB
	 * 
	 * @param option	the OptionChoice to be deleted
	 */
	void delete(OptionChoice option);


	/**
	 * Find all OptionGroups that reference an OptionChoice.
	 *
	 * @param optionId ID of the OptionChoice being checked
	 * @return descriptions of OptionGroups using the OptionChoice
	 */
	List<String> findUsageDescriptions(Long optionId);
}
