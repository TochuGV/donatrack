package ar.edu.utn.frba.ddsi.logistica.models.repositories.inMemory;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.EntregaRepository;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class inMemoryEntregaRepository implements EntregaRepository {
  private final List<Entrega> entregas = new ArrayList<>();
  private final AtomicLong idGenerator = new AtomicLong(1);
  @Override
  public Entrega save(Entrega entrega){
    if (entrega.getId() == null) {
      entrega.setId(idGenerator.getAndIncrement());
      entregas.add(entrega);
    }
    return entrega;
  }

  @Override
  public List<Entrega> findAll(){
    return new ArrayList<>(entregas);
  }

  @Override
  public Optional<Entrega> findById(Long idEntrega){
    return this.entregas.stream().filter(entrega -> entrega.getId().equals(idEntrega)).findFirst();
  }

  @Override
  public void delete(Entrega entregaABorrar) {
    if (entregaABorrar.getId() == null)
      return;
    entregas.removeIf(c -> c.getId().equals(entregaABorrar.getId()));
    }
}
