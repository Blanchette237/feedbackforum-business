package com.cmr.dev.feedbackforum.business.service.impl;

import java.nio.file.AccessDeniedException;
import java.util.ArrayList;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import com.cmr.dev.feedbackforum.business.dto.IDTO;
import com.cmr.dev.feedbackforum.business.entity.IEntity;
import com.cmr.dev.feedbackforum.business.exception.FeedbackforumBusinessException;
import com.cmr.dev.feedbackforum.business.service.IAbstractFeedbackforumService;

public abstract class AbstractFeedbackforumServiceImpl<Entity extends IEntity,
		BasicDTO extends IDTO, FullDTO extends BasicDTO, IEntityDAO extends JpaRepository<Entity, Integer>>
		implements IAbstractFeedbackforumService<Entity, BasicDTO, FullDTO, IEntityDAO> {

	private Class<Entity> entityClass;
	private Class<BasicDTO> viewClass;
	private Class<FullDTO> fullDTOClass;

	@Autowired
	@Qualifier("Feedbackforum-modelmapper")
	private ModelMapper mapper;

	public AbstractFeedbackforumServiceImpl(Class<Entity> myEntityClass, Class<BasicDTO> viewClass,
			Class<FullDTO> fullViewClass) {
		this.entityClass = myEntityClass;
		this.viewClass = viewClass;
		this.fullDTOClass = fullViewClass;
	}

	/**
	 * Create a new entity.
	 *
	 * @param view : DTO to create
	 * @return the created DTO with its generated id
	 * @throws FeedbackforumBusinessException
	 */
	@Transactional
	public FullDTO create(FullDTO view) throws FeedbackforumBusinessException {
		Entity entity = this.getModelMapper().map(view, this.entityClass);
		this.getDAO().save(entity);
		view.setId(entity.getId());
		return view;
	}

	/**
	 * Update an existing entity.
	 *
	 * @param viewToUpdate : DTO with updated values
	 * @return the updated DTO
	 * @throws FeedbackforumBusinessException if the entity does not exist
	 * @throws AccessDeniedException
	 */
	@Transactional
	public FullDTO update(FullDTO viewToUpdate) throws FeedbackforumBusinessException, AccessDeniedException {
		if (!this.getDAO().existsById(viewToUpdate.getId())) {
			throw new FeedbackforumBusinessException(
					"Entity to update does not exist: id=" + viewToUpdate.getId());
		}
		Entity entity = this.getModelMapper().map(viewToUpdate, this.entityClass);
		this.getDAO().saveAndFlush(entity);
		return viewToUpdate;
	}

	/**
	 * Delete an entity by its id.
	 *
	 * @param id : id of the entity to delete
	 * @throws FeedbackforumBusinessException
	 * @throws AccessDeniedException
	 */
	@Transactional
	public void deleteById(int id) throws FeedbackforumBusinessException, AccessDeniedException {
		this.getDAO().deleteById(id);
	}

	/**
	 * Find all entities, returned as BasicDTOs.
	 *
	 * @return list of BasicDTOs
	 */
	public List<BasicDTO> findAll() {
		List<Entity> list = this.getDAO().findAll();
		List<BasicDTO> viewList = new ArrayList<>();
		for (Entity ent : list) {
			BasicDTO view = this.getModelMapper().map(ent, this.viewClass);
			viewList.add(view);
		}
		return viewList;
	}

	/**
	 * Find an entity by its id, returned as a FullDTO.
	 *
	 * @param id : id of the entity
	 * @return FullDTO
	 * @throws FeedbackforumBusinessException if not found
	 */
	public FullDTO findById(int id) throws FeedbackforumBusinessException {
		Entity ent = this.getDAO().findById(id)
				.orElseThrow(() -> new FeedbackforumBusinessException("Entity not found: id=" + id));
		return this.getModelMapper().map(ent, this.fullDTOClass);
	}

	/**
	 * Check whether an entity with the given id exists.
	 *
	 * @param id
	 * @return true if the entity exists
	 * @throws FeedbackforumBusinessException
	 */
	public boolean ifEntityExistById(int id) throws FeedbackforumBusinessException {
		return this.getDAO().existsById(id);
	}

	/**
	 * Find an entity by its id, mapped to the requested DTO type.
	 *
	 * @param id
	 * @param type : target DTO class
	 * @return DTO of the requested type
	 * @throws FeedbackforumBusinessException if not found
	 */
	public <T extends BasicDTO> T findById(int id, Class<T> type) throws FeedbackforumBusinessException {
		Entity ent = this.getDAO().findById(id)
				.orElseThrow(() -> new FeedbackforumBusinessException("Entity not found: id=" + id));
		return this.getModelMapper().map(ent, type);
	}

	/**
	 * Returns the DAO (repository) for the current entity type.
	 *
	 * @return IEntityDAO
	 */
	public abstract IEntityDAO getDAO();

	public ModelMapper getModelMapper() {
		return this.mapper;
	}

}
