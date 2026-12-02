package cl.duocuc.seguros.liquidador.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "siniestros")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Siniestro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String numero;

    @Column(nullable = false, length = 60)
    private String tipo;

    @Column(nullable = false, length = 500)
    private String descripcion;

    @Column(name = "fecha_siniestro", nullable = false)
    private LocalDate fechaSiniestro;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 35)
    @Setter
    private EstadoSiniestro estado = EstadoSiniestro.EN_REVISION;

    @Column(name = "id_asegurado", nullable = false)
    private Long idAsegurado;

    @Column(name = "id_liquidador", nullable = false)
    @Setter
    private Long idLiquidador;

    @OneToMany(mappedBy = "siniestro", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<DocumentoSolicitado> documentos = new ArrayList<>();

    public Siniestro(String numero, String tipo, String descripcion, LocalDate fechaSiniestro, Long idAsegurado, Long idLiquidador) {
        this.numero = numero;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.fechaSiniestro = fechaSiniestro;
        this.idAsegurado = idAsegurado;
        this.idLiquidador = idLiquidador;
    }

    public boolean estaCerrado() {
        return estado == EstadoSiniestro.LIQUIDADO || estado == EstadoSiniestro.RECHAZADO;
    }

    public DocumentoSolicitado agregarDocumento(String nombre, String descripcion) {
        DocumentoSolicitado doc = new DocumentoSolicitado(nombre, descripcion, this);
        documentos.add(doc);
        return doc;
    }
}
