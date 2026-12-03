package com.aquachile.psicolaboralApi.Config;

import com.aquachile.psicolaboralApi.Candidato.Candidato;
import com.aquachile.psicolaboralApi.Candidato.CandidatoRepository;
import com.aquachile.psicolaboralApi.Enum.Modalidad;
import com.aquachile.psicolaboralApi.OfertaLaboral.OfertaLaboral;
import com.aquachile.psicolaboralApi.OfertaLaboral.OfertaRepository;
import com.aquachile.psicolaboralApi.Solicitud.Solicitud;
import com.aquachile.psicolaboralApi.Solicitud.SolicitudRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class DataSeederPrueba implements CommandLineRunner {   // TEMPORAL: borrar antes de entregar

    private final OfertaRepository ofertaRepo;
    private final CandidatoRepository candidatoRepo;
    private final SolicitudRepository solicitudRepo;

    @Override
    public void run(String... args) {
        if (solicitudRepo.count() > 0) return;

        OfertaLaboral o = new OfertaLaboral();
        o.setCargo("Analista de Calidad");
        o.setCategoria("Calidad");
        o.setUbicacion("Puerto Montt");
        o.setModalidad(Modalidad.values()[0]);      // el primer valor de tu enum, sea cual sea
        o.setCupos(2);
        o.setDescripcion("Oferta de prueba");
        o.setPublicada(true);
        o.setFechaPublicacion(LocalDate.now());
        o = ofertaRepo.save(o);

        crearSolicitud(o, "Candidato Uno", "candidato1@correo.cl", "11.111.111-1");
        crearSolicitud(o, "Candidato Dos", "candidato2@correo.cl", "22.222.222-2");
    }

    private void crearSolicitud(OfertaLaboral oferta, String nombre, String email, String rut) {
        Candidato c = new Candidato();
        c.setNombre(nombre);
        c.setEmail(email);
        c.setRut(rut);
        c.setTelefono("+56900000000");
        c = candidatoRepo.save(c);

        Solicitud s = new Solicitud();
        s.setCandidato(c);
        s.setOferta(oferta);
        s.setCargo(oferta.getCargo());
        s.setFamiliaCargo(oferta.getCategoria());
        solicitudRepo.save(s);
    }
}
