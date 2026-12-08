package com.makersacademy.acebook.repository;

import com.makersacademy.acebook.model.Message;
import org.springframework.data.repository.CrudRepository;

public interface MessageRepository extends CrudRepository <Message, Long>{

}
