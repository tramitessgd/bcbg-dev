package org.bcbg.ws.repository.origami;

import java.util.Date;
import java.util.List;
import org.bcbg.ws.entities.origami.TramitesDespachoDetalle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;

/**
 *
 * @author jorge.celi
 */
public interface TramitesDespachoDetalleRepository extends JpaRepository<TramitesDespachoDetalle, Long>,
        PagingAndSortingRepository<TramitesDespachoDetalle, Long>,
        JpaSpecificationExecutor<TramitesDespachoDetalle> {
    
    @Query(value = "select * from dbo.tramite_despacho_detalle td where " +
      " td.START_TIME_ between :fechaDesde AND :fechaHasta "+
      " and td.terminado='Finalizado' ", nativeQuery = true)
    List<TramitesDespachoDetalle> getTramitesDetalleFinalizados(@Param("fechaDesde") Date fechaDesde
            , @Param("fechaHasta") Date fechaHasta);
    
    @Query(value = "select * from dbo.tramite_despacho_detalle td where " +
      " td.START_TIME_ between :fechaDesde AND :fechaHasta "+
      " and td.terminado='Pendiente'", nativeQuery = true)
    List<TramitesDespachoDetalle> getTramitesDetallePendientes(@Param("fechaDesde") Date fechaDesde
            , @Param("fechaHasta") Date fechaHasta);
    
        @Query(value = "select * from dbo.tramite_despacho_detalle td where " +
      " td.START_TIME_ between :fechaDesde AND :fechaHasta "+
      " and (td.terminado='Pendiente' or td.terminado='Finalizado') ", nativeQuery = true)
    List<TramitesDespachoDetalle> getTramitesDetallePendientesFinalizados(@Param("fechaDesde") Date fechaDesde
            , @Param("fechaHasta") Date fechaHasta);
    
        @Query(value = "select * from dbo.tramite_despacho_detalle td where " +
      " td.START_TIME_ between :fechaDesde AND :fechaHasta "+
      " and td.terminado='Finalizado' and td.departamento_id=:id ", nativeQuery = true)
    List<TramitesDespachoDetalle> getTramitesDetalleFinalizadosByDepartamento(@Param("fechaDesde") Date fechaDesde
            , @Param("fechaHasta") Date fechaHasta,int id);
    
    @Query(value = "select * from dbo.tramite_despacho_detalle td where " +
      " td.START_TIME_ between :fechaDesde AND :fechaHasta "+
      " and td.terminado='Pendiente' and td.departamento_id=:id ", nativeQuery = true)
    List<TramitesDespachoDetalle> getTramitesDetallePendientesByDepartamento(@Param("fechaDesde") Date fechaDesde
            , @Param("fechaHasta") Date fechaHasta,int id);
    
    @Query(value = "select * from dbo.tramite_despacho_detalle td where " +
      " td.START_TIME_ between :fechaDesde AND :fechaHasta "+
      " and (td.terminado='Pendiente' or td.terminado='Finalizado') and td.departamento_id=:id ", nativeQuery = true)
    List<TramitesDespachoDetalle> getTramitesDetallePendientesFinalizadosByDepartamento(@Param("fechaDesde") Date fechaDesde
            , @Param("fechaHasta") Date fechaHasta,int id);
    
    @Query(value = "select * from dbo.tramite_despacho_detalle td where "+
            " td.START_TIME_ between :fechaDesde AND :fechaHasta "+
            " order by td.codigo ", nativeQuery = true)
    List<TramitesDespachoDetalle> getAllTramites(@Param("fechaDesde") Date fechaDesde
            , @Param("fechaHasta") Date fechaHasta);
    
}
