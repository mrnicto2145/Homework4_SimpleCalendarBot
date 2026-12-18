package com.simplecalendarbot.simplebot.complaint;

import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Жалобы в памяти. Теряются при перезапуске бота.
 */
@Repository
public class InMemoryComplaintRepository implements ComplaintRepository {

    private final Map<Long, Complaint> complaints = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    @Override
    public Complaint add(long chatId, String text, LocalDate createdAt,
                         LocalDate fakeDeadline, LocalDate realDeadline) {
        Complaint complaint = new Complaint(nextId.getAndIncrement(), chatId, text,
                createdAt, fakeDeadline, realDeadline, false);
        complaints.put(complaint.id(), complaint);
        return complaint;
    }

    @Override
    public List<Complaint> findByChat(long chatId) {
        return complaints.values().stream()
                .filter(complaint -> complaint.chatId() == chatId)
                .sorted(Comparator.comparingLong(Complaint::id))
                .toList();
    }

    @Override
    public Optional<Complaint> findById(long chatId, long id) {
        return Optional.ofNullable(complaints.get(id))
                .filter(complaint -> complaint.chatId() == chatId);
    }

    @Override
    public void update(Complaint complaint) {
        complaints.replace(complaint.id(), complaint);
    }
}
