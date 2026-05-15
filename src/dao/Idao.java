package dao;

import java.util.List;
public interface Idao<T> {
	T findById(int id);
	List<T> getAll();
	void update(T object);
	void delete(T object);
	void add(T object);

}
