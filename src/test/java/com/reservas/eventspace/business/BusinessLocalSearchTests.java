package com.reservas.eventspace.business;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.reservas.eventspace.entity.EntityLocal;
import com.reservas.eventspace.repository.RepositoryImagenLocal;
import com.reservas.eventspace.repository.RepositoryLocal;
import com.reservas.eventspace.repository.RepositoryLocalServicio;
import com.reservas.eventspace.repository.RepositoryServicio;
import com.reservas.eventspace.repository.RepositoryUsuario;
import com.reservas.eventspace.dto.response.ResponseLocal;

class BusinessLocalSearchTests {

    @Test
    void approvingPendingLocalPersistsAndReturnsActiveState() {
        RepositoryLocal repositoryLocal = mock(RepositoryLocal.class);
        RepositoryLocalServicio repositoryLocalServicio = mock(RepositoryLocalServicio.class);
        RepositoryServicio repositoryServicio = mock(RepositoryServicio.class);
        RepositoryImagenLocal repositoryImagenLocal = mock(RepositoryImagenLocal.class);
        EntityLocal local = new EntityLocal();
        local.setIdLocal("pending-local");
        local.setEstado("PENDIENTE");
        when(repositoryLocal.findById(local.getIdLocal())).thenReturn(Optional.of(local));
        when(repositoryLocalServicio.findByIdLocal(local.getIdLocal())).thenReturn(List.of());
        when(repositoryServicio.findAllById(List.of())).thenReturn(List.of());
        when(repositoryImagenLocal.findByIdLocalOrderByOrdenAsc(local.getIdLocal())).thenReturn(List.of());

        BusinessLocal business = new BusinessLocal(
                repositoryLocal,
                repositoryLocalServicio,
                repositoryServicio,
                repositoryImagenLocal,
                mock(BusinessUsuario.class),
                mock(BusinessServicio.class));

        ResponseLocal result = business.aprobar(local.getIdLocal());

        assertThat(result.getEstado()).isEqualTo("ACTIVO");
        assertThat(local.getEstado()).isEqualTo("ACTIVO");
        verify(repositoryLocal).save(local);
    }

    @Test
    void searchesEveryLocationFieldIgnoringCaseAndAccents() {
        RepositoryLocal repositoryLocal = mock(RepositoryLocal.class);
        RepositoryLocalServicio repositoryLocalServicio = mock(RepositoryLocalServicio.class);
        RepositoryServicio repositoryServicio = mock(RepositoryServicio.class);
        RepositoryImagenLocal repositoryImagenLocal = mock(RepositoryImagenLocal.class);
        EntityLocal local = new EntityLocal();
        local.setIdLocal("demo-local");
        local.setNombre("Salón de eventos");
        local.setDireccion("Av. Larco 123");
        local.setDistrito("San José");
        local.setCiudad("Lima");

        when(repositoryLocal.findByEstado("ACTIVO")).thenReturn(List.of(local));
        when(repositoryLocalServicio.findByIdLocal(local.getIdLocal())).thenReturn(List.of());
        when(repositoryServicio.findAllById(List.of())).thenReturn(List.of());
        when(repositoryImagenLocal.findByIdLocalOrderByOrdenAsc(local.getIdLocal())).thenReturn(List.of());

        BusinessLocal business = new BusinessLocal(
                repositoryLocal,
                repositoryLocalServicio,
                repositoryServicio,
                repositoryImagenLocal,
                mock(BusinessUsuario.class),
                mock(BusinessServicio.class));

        List<ResponseLocal> result = business.buscarPublicos("SALON JOSE LIMA LARCO", null, null, null, null);

        assertThat(result).extracting(ResponseLocal::getIdLocal).containsExactly("demo-local");
    }

    @Test
    void returnsNoResultsWhenSearchTermsDoNotMatch() {
        RepositoryLocal repositoryLocal = mock(RepositoryLocal.class);
        EntityLocal local = new EntityLocal();
        local.setIdLocal("demo-local");
        local.setNombre("Salón de eventos");
        local.setDireccion("Av. Larco 123");
        local.setDistrito("Miraflores");
        local.setCiudad("Lima");
        when(repositoryLocal.findByEstado("ACTIVO")).thenReturn(List.of(local));

        BusinessLocal business = new BusinessLocal(
                repositoryLocal,
                mock(RepositoryLocalServicio.class),
                mock(RepositoryServicio.class),
                mock(RepositoryImagenLocal.class),
                mock(BusinessUsuario.class),
                mock(BusinessServicio.class));

        assertThat(business.buscarPublicos("Barranco", null, null, null, null)).isEmpty();
    }
}
