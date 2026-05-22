package ua.com.project.dao;

import java.util.List;

// T — це "Generic" (шаблон), який дозволить використовувати цей інтерфейс для будь-якої сутності
public interface GeneralDao<T> {

    void save(T entity);

    void update(T entity);

    void delete(Long id);

    T findById(Long id);

    List<T> findAll();
}