package org.bcbg.ws.repository.origami;

import java.util.Calendar;
import org.bcbg.ws.entities.origami.TramitesDespacho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author jorge.celi
 */
public interface TramitesDespachoRepository extends JpaRepository<TramitesDespacho, Long>,
        PagingAndSortingRepository<TramitesDespacho, Long>,
        JpaSpecificationExecutor<TramitesDespacho>{
    
    @Query(value = "select * from dbo.tramite_despacho ta where " +
          "CONVERT(date,ta.START_TIME_) between :fechaDesde AND :fechaHasta "+
          " and ta.terminado=1 and ta.departamento_id=:id", nativeQuery = true)
    List<TramitesDespacho> getTramitesFinalizadosByDepartamento(@Param("fechaDesde") Date fechaDesde
            , @Param("fechaHasta") Date fechaHasta,int id);    
    
    @Query(value = "select * from dbo.tramite_despacho ta where " +
      "CONVERT(date,ta.START_TIME_) between :fechaDesde AND :fechaHasta "+
      " and ta.terminado=0 and ta.departamento_id=:id", nativeQuery = true)
    List<TramitesDespacho> getTramitesPendientesByDepartamento(@Param("fechaDesde") Date fechaDesde
            , @Param("fechaHasta") Date fechaHasta, int id);
    
        @Query(value = "select * from dbo.tramite_despacho ta where " +
      "CONVERT(date,ta.START_TIME_) between :fechaDesde AND :fechaHasta "+
      " and (ta.terminado=0 or ta.terminado=1) and ta.departamento_id=:id", nativeQuery = true)
    List<TramitesDespacho> getTramitesPendientesFinalizadosByDepartamento(@Param("fechaDesde") Date fechaDesde
            , @Param("fechaHasta") Date fechaHasta, int id);
    
    @Query(value = "select * from dbo.tramite_despacho ta where " +
      " ta.START_TIME_ between :fechaDesde AND :fechaHasta "+
      " and ta.terminado=1", nativeQuery = true)
    List<TramitesDespacho> getTramitesFinalizados(@Param("fechaDesde") Date fechaDesde
            , @Param("fechaHasta") Date fechaHasta);
    
    @Query(value = "select * from dbo.tramite_despacho ta where " +
      " ta.START_TIME_ between :fechaDesde AND :fechaHasta "+
      " and ta.terminado=0", nativeQuery = true)
    List<TramitesDespacho> getTramitesPendientes(@Param("fechaDesde") Date fechaDesde
            , @Param("fechaHasta") Date fechaHasta);
    
        @Query(value = "select * from dbo.tramite_despacho ta where " +
      " ta.START_TIME_ between :fechaDesde AND :fechaHasta "+
      " and (ta.terminado=0 or ta.terminado=1) ", nativeQuery = true)
    List<TramitesDespacho> getTramitesPendientesFinalizados(@Param("fechaDesde") Date fechaDesde
            , @Param("fechaHasta") Date fechaHasta);
    
    @Query("SELECT new org.bcbg.ws.entities.origami.TramitesDespacho(th.id,th.codigo,th.descripcion,th.dias,"+
           "th.nombre,th.fechaIngreso,th.fechaEntrega,th.duracion,th.finalizado,th.departamento_id)"+
           " FROM TramitesDespacho th")
    List<TramitesDespacho> findAllTramites();
    
    @Query(value = "select * from dbo.tramite_despacho ta where "+
            " ta.START_TIME_ between :fechaDesde AND :fechaHasta "+
            " order by ta.START_TIME_ desc ", nativeQuery = true)
    List<TramitesDespacho> getAllTramites(@Param("fechaDesde") Date fechaDesde
            , @Param("fechaHasta") Date fechaHasta);
    
    @Query(value = "SELECT new org.bcbg.ws.entities.origami.TramitesDespacho(count(ta)) FROM TramitesDespacho ta " +
          " WHERE ta.fechaIngreso between :fechaDesde AND :fechaHasta "+
          " AND ta.terminado=0 and ta.departamento_id=:id "+
          " GROUP BY ta.terminado")
    TramitesDespacho findCustomerTramitesPendientes(@Param("fechaDesde") Date fechaDesde
            , @Param("fechaHasta") Date fechaHasta, int id);

    @Query(value = "SELECT new org.bcbg.ws.entities.origami.TramitesDespacho(count(ta)) FROM TramitesDespacho ta  " +
          " WHERE ta.fechaIngreso between :fechaDesde AND :fechaHasta "+
          " AND ta.terminado=1 and ta.departamento_id=:id "+
          " GROUP BY ta.terminado")
    TramitesDespacho findCustomerTramitesTerminados(@Param("fechaDesde") Date fechaDesde
            , @Param("fechaHasta") Date fechaHasta, int id);
    
    @Query(value = "select count(ta.codigo) from dbo.tramite_despacho ta where " +
          "ta.terminado=0 group by ta.terminado", nativeQuery = true)
    Optional<List<TramitesDespacho>> findTramitesPendientes();

    @Query(value = "select count(ta.codigo) from dbo.tramite_despacho ta where " +
          "ta.terminado=1 group by ta.terminado", nativeQuery = true)
    Optional<List<TramitesDespacho>> findTramitesTerminados();
    
    @Query(value = "SELECT new org.bcbg.ws.entities.origami.TramitesDespacho(count(t)) FROM TramitesDespacho t " +
        "WHERE  t.terminado=0 " +
        "GROUP BY t.terminado ")
    TramitesDespacho findAllCustomerTramitesPendientes();
    
    @Query(value = "SELECT new org.bcbg.ws.entities.origami.TramitesDespacho(count(t)) FROM TramitesDespacho t " +
        "WHERE  t.terminado=1 " +
        "GROUP BY t.terminado ")
    TramitesDespacho findAllCustomerTramitesTerminados();
    
    @Query(value = "select * from dbo.tramite_despacho ta where " +
      "CONVERT(date,ta.START_TIME_) between :fechaDesde AND :fechaHasta "+
      " and ta.terminado=1 and ta.departamento_id=:id", nativeQuery = true)
    List<TramitesDespacho> getDetalleTramitesFinalizadosByDepartamento(@Param("fechaDesde") Date fechaDesde
            , @Param("fechaHasta") Date fechaHasta,int id);   
    
    @Query("SELECT  new org.bcbg.ws.entities.origami.TramitesDespacho(t.nombre, count(t)) FROM TramitesDespacho t " +
      " WHERE FUNCTION('YEAR' , t.fechaIngreso)=:year "+
      " GROUP BY t.nombre ")
    List<TramitesDespacho> getAllDepartamentoTramites(@Param("year") int year); 
    
}
