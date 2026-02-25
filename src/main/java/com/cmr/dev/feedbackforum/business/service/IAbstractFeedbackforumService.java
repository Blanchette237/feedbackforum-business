package com.cmr.dev.feedbackforum.business.service;

import java.nio.file.AccessDeniedException;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cmr.dev.feedbackforum.business.exception.FeedbackforumBusinessException;

public interface IAbstractFeedbackforumService<Entity, BasicDTO, FullDTO extends BasicDTO,
		IEntityDAO extends JpaRepository<Entity, Integer>> {

	/**
	 * Create a new entity.
	 *
	 * @param ent : DTO to create
	 * @return the created DTO with its generated id
	 * @throws FeedbackforumBusinessException
	 */
	public FullDTO create(FullDTO ent) throws FeedbackforumBusinessException;

	/**
	 * Update an existing entity.
	 *
	 * @param entToUpdate : DTO with updated values
	 * @throws FeedbackforumBusinessException if the entity does not exist
	 * @throws AccessDeniedException
	 */
	public FullDTO update(FullDTO entToUpdate) throws FeedbackforumBusinessException, AccessDeniedException;

	/**
	 * Delete an entity by its id.
	 *
	 * @param id : id of the entity to delete
	 * @throws FeedbackforumBusinessException
	 * @throws AccessDeniedException
	 */
	public void deleteById(int id) throws FeedbackforumBusinessException, AccessDeniedException;

	/**
	 * Find all entities, returned as BasicDTOs.
	 *
	 * @return list of BasicDTOs
	 */
	public List<BasicDTO> findAll();

	/**
	 * Find an entity by its id, returned as a FullDTO.
	 *
	 * @param id : id of the entity
	 * @return FullDTO
	 * @throws FeedbackforumBusinessException if not found
	 */
	public FullDTO findById(int id) throws FeedbackforumBusinessException;

	/**
	 * Check whether an entity with the given id exists.
	 *
	 * @param id
	 * @return true if the entity exists
	 * @throws FeedbackforumBusinessException
	 */
	public boolean ifEntityExistById(int id) throws FeedbackforumBusinessException;

	/**
	 * Find an entity by its id, mapped to the requested DTO type.
	 *
	 * @param id
	 * @param type : target DTO class
	 * @return DTO of the requested type
	 * @throws FeedbackforumBusinessException if not found
	 */
	public <T extends BasicDTO> T findById(int id, Class<T> type) throws FeedbackforumBusinessException;

	/**
	 * Returns the DAO (repository) for the current entity type.
	 *
	 * @return IEntityDAO
	 */
	public IEntityDAO getDAO();

}
