package ro.mpp2025;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import com.google.protobuf.Timestamp;
import ro.mpp2025.Services.IAgentiiService;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class AgentiiGrpcAdapter extends AgentiiServiceGrpc.AgentiiServiceImplBase {
    private final IAgentiiService svc;
    private final Map<Long, List<StreamObserver<TichetNotification>>> watchers = new ConcurrentHashMap<>();
    private final Set<Long> loggedUsers = ConcurrentHashMap.newKeySet();

    public AgentiiGrpcAdapter(IAgentiiService svc) {
        this.svc = svc;
    }

    @Override
    public void subscribeTichete(AngajatId req, StreamObserver<TichetNotification> resp) {
        watchers
                .computeIfAbsent(req.getId(), id -> new CopyOnWriteArrayList<>())
                .add(resp);
    }

    @Override
    public void addAngajat(Angajat req, StreamObserver<Empty> resp) {
        ro.mpp2025.Models.Angajat domain = toDomain(req);
        svc.register(domain);
        resp.onNext(Empty.newBuilder().build());
        resp.onCompleted();
    }

    @Override
    public void getAngajatById(AngajatId req, StreamObserver<Angajat> resp) {
        resp.onError(new UnsupportedOperationException("getAngajatById not implemented"));
    }

    @Override
    public void listZboruri(Empty req, StreamObserver<ZborList> resp) {
        List<ro.mpp2025.Models.Zbor> flights = svc.getZboruriAvailable();
        ZborList.Builder builder = ZborList.newBuilder();
        for (ro.mpp2025.Models.Zbor z : flights) {
            builder.addZboruri(toProto(z));
        }
        resp.onNext(builder.build());
        resp.onCompleted();
    }

    @Override
    public void bookTichet(Tichet req, StreamObserver<Empty> resp) {
        ro.mpp2025.Models.Tichet domain = toDomain(req);
        svc.addTichet(domain);
        resp.onNext(Empty.newBuilder().build());
        resp.onCompleted();
        notifySubscribers(req);
    }

    @Override
    public void login(Angajat req, StreamObserver<Angajat> resp) {
        try {
            // încercăm autentificarea și obținem modelul
            ro.mpp2025.Models.Angajat domain = svc.login(toDomain(req), null);
            Long userId = domain.getId();
            // Verificăm și adăugăm în set-ul celor conectați (add returnează false dacă deja există)
            if (!loggedUsers.add(userId)) {
                throw new RuntimeException("Angajatul este deja conectat");
            }

            // construim răspunsul fără parolă
            Angajat.Builder builder = Angajat.newBuilder()
                    .setId(domain.getId())
                    .setUsername(domain.getUsername())
                    .setPassword("")
                    .setNume(domain.getNume())
                    .setPrenume(domain.getPrenume());
            if (domain.getAgentie() != null) {
                builder.setAgentie(toProto(domain.getAgentie()));
            }

            resp.onNext(builder.build());
            resp.onCompleted();
        } catch (RuntimeException ex) {
            Status st = Status.ALREADY_EXISTS
                    .withDescription(ex.getMessage())
                    .withCause(ex);
            resp.onError(st.asRuntimeException());
        }
    }

    @Override
    public void logout(Angajat req, StreamObserver<Empty> resp) {
        ro.mpp2025.Models.Angajat domain = toDomain(req);
        svc.logout(domain, null);
        // Eliminăm utilizatorul din set-ul celor conectați
        loggedUsers.remove(domain.getId());
        // Eliminăm și subscrierile dacă există
        watchers.remove(domain.getId());

        resp.onNext(Empty.newBuilder().build());
        resp.onCompleted();
    }

    @Override
    public void getZboruriDataSiDestinatie(DateDestReq req, StreamObserver<ZborList> resp) {
        Instant instant = Instant.ofEpochSecond(req.getDate().getSeconds(), req.getDate().getNanos());
        LocalDateTime dt = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        List<ro.mpp2025.Models.Zbor> flights = svc.getZboruriDataSiDestinatie(dt.toLocalDate(), req.getDestinatie());
        ZborList.Builder builder = ZborList.newBuilder();
        for (ro.mpp2025.Models.Zbor z : flights) {
            builder.addZboruri(toProto(z));
        }
        resp.onNext(builder.build());
        resp.onCompleted();
    }

    @Override
    public void getDestinatii(Empty req, StreamObserver<StringList> resp) {
        List<String> dests = svc.getDestinatii();
        StringList.Builder builder = StringList.newBuilder();
        builder.addAllValues(dests);
        resp.onNext(builder.build());
        resp.onCompleted();
    }

    @Override
    public void getZboruriAvailable(Empty req, StreamObserver<ZborList> resp) {
        listZboruri(req, resp);
    }

    private void notifySubscribers(Tichet tichet) {
        TichetNotification note = TichetNotification.newBuilder().setTichet(tichet).build();
        for (List<StreamObserver<TichetNotification>> observers : watchers.values()) {
            for (StreamObserver<TichetNotification> observer : observers) {
                try {
                    observer.onNext(note);
                } catch (Exception e) {
                    System.err.println("Error sending notification: " + e.getMessage());
                }
            }
        }
    }

    // Metode de conversie între protos și domain
    private ro.mpp2025.Models.Agentie toDomain(Agentie p) {
        return new ro.mpp2025.Models.Agentie(p.getId(), p.getNume());
    }
    private Agentie toProto(ro.mpp2025.Models.Agentie d) {
        if (d == null) return Agentie.newBuilder().build();
        return Agentie.newBuilder().setId(d.getId()).setNume(d.getNume()).build();
    }
    private ro.mpp2025.Models.Angajat toDomain(Angajat p) {
        return new ro.mpp2025.Models.Angajat(
                p.getId(),
                toDomain(p.getAgentie()),
                p.getNume(),
                p.getPrenume(),
                p.getUsername(),
                p.getPassword()
        );
    }
    private Angajat toProto(ro.mpp2025.Models.Angajat d) {
        return Angajat.newBuilder()
                .setId(d.getId())
                .setAgentie(toProto(d.getAgentie()))
                .setNume(d.getNume())
                .setPrenume(d.getPrenume())
                .setUsername(d.getUsername())
                .setPassword(d.getPassword())
                .build();
    }
    private ro.mpp2025.Models.Zbor toDomain(Zbor p) {
        Instant inst = Instant.ofEpochSecond(p.getDataSiOraPlecarii().getSeconds(), p.getDataSiOraPlecarii().getNanos());
        return new ro.mpp2025.Models.Zbor(
                p.getId(),
                p.getDestinatia(),
                LocalDateTime.ofInstant(inst, ZoneId.systemDefault()),
                p.getAeroport(),
                p.getNumarLocuriDisponibile(),
                p.getPret()
        );
    }
    private Zbor toProto(ro.mpp2025.Models.Zbor d) {
        Timestamp ts = Timestamp.newBuilder()
                .setSeconds(d.getDataSiOraPlecarii().atZone(ZoneId.systemDefault()).toEpochSecond())
                .setNanos(d.getDataSiOraPlecarii().getNano())
                .build();
        return Zbor.newBuilder()
                .setId(d.getId())
                .setDestinatia(d.getDestinatia())
                .setDataSiOraPlecarii(ts)
                .setAeroport(d.getAeroport())
                .setNumarLocuriDisponibile(d.getNumarLocuriDisponibile())
                .setPret(d.getPret())
                .build();
    }
    private ro.mpp2025.Models.Tichet toDomain(Tichet p) {
        var a = toDomain(p.getAngajat());
        var z = toDomain(p.getZbor());
        return new ro.mpp2025.Models.Tichet(a, z, p.getNumar());
    }
    private Tichet toProto(ro.mpp2025.Models.Tichet d) {
        TicketId id = TicketId.newBuilder()
                .setAngajatId(d.getAngajat().getId())
                .setZborId(d.getZbor().getId())
                .build();
        return Tichet.newBuilder()
                .setId(id)
                .setNumar(d.getNumar())
                .setAngajat(toProto(d.getAngajat()))
                .setZbor(toProto(d.getZbor()))
                .build();
    }
}
