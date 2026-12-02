package cl.duocuc.seguros.liquidador.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "documentos_solicitados")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DocumentoSolicitado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(length = 300)
    private String descripcion;

    @Column(nullable = false)
    @Setter
    private boolean recibido = false;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_siniestro")
    private Siniestro siniestro;

    public DocumentoSolicitado(String nombre, String descripcion, Siniestro siniestro) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.siniestro = siniestro;
    }
}
