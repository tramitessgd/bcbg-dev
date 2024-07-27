package org.bcbg.zull.repository;

import org.bcbg.zull.entity.Usuario;
import org.springframework.cache.annotation.CachePut;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import org.springframework.cache.annotation.Cacheable;


public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Usuario findByUsuarioNombre(String usuario);



}
