package com.travel_ease.travel_ease.service;

import com.travel_ease.travel_ease.entity.*;
import com.travel_ease.travel_ease.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class Services {
    @Service public static class TravelInterestService {
        @Autowired TravelInterestRepository repo;
        public TravelInterest save(TravelInterest t){ return repo.save(t); }
        public List<TravelInterest> findAll(){ return repo.findAll(); }
        public Optional<TravelInterest> findById(UUID id){ return repo.findById(id); }
        public TravelInterest update(UUID id, TravelInterest t){ t.setId(id); return repo.save(t); }
        @Transactional
        public String delete(UUID id){
            if(repo.findById(id).isEmpty()) return "NF";
            repo.deleteJoinRows(id);
            repo.deleteById(id);
            return "OK";
        }
        public List<TravelInterest> findUnused(){ return repo.findUnused(); }
    }
    @Service public static class AgencyBranchService {
        @Autowired AgencyBranchRepository repo;
        public String save(AgencyBranch a){
            if(repo.findByBranchNumber(a.getBranchNumber()).isPresent()) return "DUP";
            repo.save(a); return "OK";
        }
        public List<AgencyBranch> findAll(){ return repo.findAll(); }
        public Optional<AgencyBranch> findById(UUID id){ return repo.findById(id); }
        public String update(UUID id, AgencyBranch a){
            Optional<AgencyBranch> existing = repo.findByBranchNumber(a.getBranchNumber());
            if(existing.isPresent() && !existing.get().getId().equals(id)) return "DUP";
            a.setId(id); repo.save(a); return "OK";
        }
        public void delete(UUID id){ repo.deleteById(id); }
        public List<AgencyBranch> findFree(){ return repo.findFree(); }
        public Optional<AgencyBranch> findByBranchNumber(int n){ return repo.findByBranchNumber(n); }
    }
    @Service public static class TravelAgentService {
        @Autowired TravelAgentRepository repo;
        @Autowired TravelInterestRepository tiRepo;
        @Autowired AgencyBranchRepository abRepo;
        public TravelAgent save(TravelAgent t){ return repo.save(t); }
        public List<TravelAgent> findAll(){ return repo.findAll(); }
        public Optional<TravelAgent> findById(UUID id){ return repo.findById(id); }
        public TravelAgent update(UUID id, TravelAgent t){ t.setId(id); return repo.save(t); }
        public void delete(UUID id){ repo.deleteById(id); }
        public List<TravelAgent> findByTravelInterest(String name){ return repo.findByTravelInterestName(name); }
        public String addInterest(UUID agentId, UUID interestId){
            Optional<TravelAgent> a = repo.findById(agentId);
            if(a.isEmpty()) return "NA";
            Optional<TravelInterest> ti = tiRepo.findById(interestId);
            if(ti.isEmpty()) return "NI";
            if(a.get().getTravelInterests().contains(ti.get())) return "DUP";
            a.get().getTravelInterests().add(ti.get());
            repo.save(a.get());
            return "OK";
        }
        public String changeBranch(UUID agentId, int branchNumber){
            Optional<TravelAgent> a = repo.findById(agentId);
            if(a.isEmpty()) return "NA";
            Optional<AgencyBranch> b = abRepo.findByBranchNumber(branchNumber);
            if(b.isEmpty()) return "NB";
            if(repo.existsByAgencyBranch(b.get()) && (a.get().getAgencyBranch()==null || !a.get().getAgencyBranch().getId().equals(b.get().getId()))) return "TAKEN";
            a.get().setAgencyBranch(b.get());
            repo.save(a.get());
            return "OK";
        }
    }
    @Service public static class TravelerService {
        @Autowired TravelerRepository repo;
        @Autowired TravelAgentRepository taRepo;
        public Traveler save(Traveler t){ return repo.save(t); }
        public List<Traveler> findAll(){ return repo.findAll(); }
        public Optional<Traveler> findById(UUID id){ return repo.findById(id); }
        public Traveler update(UUID id, Traveler t){ t.setId(id); return repo.save(t); }
        public void delete(UUID id){ repo.deleteById(id); }
        public List<Traveler> byNationality(String n){ return repo.findByNationalityIgnoreCaseOrderByLastNameAsc(n); }
        public List<Traveler> ofAgent(UUID id){ return repo.findByTravelAgentId(id); }
        public boolean agentExists(UUID id){ return taRepo.existsById(id); }
    }
    @Service public static class TripPlanService {
        @Autowired TripPlanRepository repo;
        @Autowired TripExpenseRepository teRepo;
        public TripPlan save(TripPlan t, String[] err){
            if(t.getDepartureDate().isBefore(LocalDate.now())) { err[0]="PAST"; return null; }
            if(t.getTravelAgent()!=null && repo.existsByTravelAgentAndDepartureDateAndStatusNot(t.getTravelAgent(), t.getDepartureDate(), TripStatus.ABANDONED)) { err[0]="DUP"; return null; }
            t.setStatus(TripStatus.DRAFTED);
            return repo.save(t);
        }
        public List<TripPlan> findAll(){ return repo.findAll(); }
        public Optional<TripPlan> findById(UUID id){ return repo.findById(id); }
        public TripPlan update(UUID id, TripPlan t){ t.setId(id); t.setStatus(repo.findById(id).get().getStatus()); return repo.save(t); }
        public String delete(UUID id){
            Optional<TripPlan> tp = repo.findById(id);
            if(tp.isEmpty()) return "NF";
            if(teRepo.existsByTripPlan(tp.get())) return "HAS";
            repo.deleteById(id);
            return "OK";
        }
        public List<TripPlan> byStatus(TripStatus s){ return repo.findByStatusOrderByDepartureDateAsc(s); }
        public List<TripPlan> between(LocalDate s, LocalDate e){ return repo.findByDepartureDateBetweenOrderByDepartureDateAsc(s,e); }
        public List<Object[]> stats(){ return repo.countByStatus(); }
        @Transactional
        public int cancelDay(UUID agentId, LocalDate date){ return repo.cancelDay(agentId, date); }
        public Page<TripPlan> findPage(Pageable p){ return repo.findAll(p); }
        public TripPlan changeStatus(UUID id, TripStatus newStatus){
            Optional<TripPlan> tp = repo.findById(id);
            if(tp.isEmpty()) return null;
            TripStatus cur = tp.get().getStatus();
            boolean ok = false;
            if(cur==TripStatus.DRAFTED && (newStatus==TripStatus.FINALIZED || newStatus==TripStatus.ABANDONED)) ok=true;
            if(cur==TripStatus.FINALIZED && (newStatus==TripStatus.TRAVELLED || newStatus==TripStatus.ABANDONED)) ok=true;
            if(!ok) return null;
            tp.get().setStatus(newStatus);
            return repo.save(tp.get());
        }
    }
    @Service public static class TripExpenseService {
        @Autowired TripExpenseRepository repo;
        @Autowired TripPlanRepository tpRepo;
        public TripExpense save(TripExpense te, UUID tripPlanId, String[] err){
            Optional<TripPlan> tp = tpRepo.findById(tripPlanId);
            if(tp.isEmpty()){ err[0]="NF"; return null; }
            if(tp.get().getStatus()!=TripStatus.TRAVELLED){ err[0]="NOTTRAVELLED"; return null; }
            te.setTripPlan(tp.get());
            te.setRecordedDate(LocalDate.now());
            return repo.save(te);
        }
        public List<TripExpense> findAll(){ return repo.findAll(); }
        public Optional<TripExpense> findById(UUID id){ return repo.findById(id); }
        public void delete(UUID id){ repo.deleteById(id); }
        public List<TripExpense> byTraveler(String passport){ return repo.findByTravelerPassport(passport); }
    }
    @Service public static class DashboardService {
        @Autowired TravelerRepository trRepo;
        @Autowired TravelAgentRepository taRepo;
        @Autowired AgencyBranchRepository abRepo;
        @Autowired TripPlanRepository tpRepo;
        @Autowired TripExpenseRepository teRepo;
        public Map<String,Long> summary(){
            Map<String,Long> m = new LinkedHashMap<>();
            m.put("travelers", trRepo.count());
            m.put("travelAgents", taRepo.count());
            m.put("freeAgencyBranches", (long) abRepo.findFree().size());
            m.put("departuresToday", tpRepo.countByDepartureDate(LocalDate.now()));
            m.put("drafted", tpRepo.countByStatus(TripStatus.DRAFTED));
            m.put("expenses", teRepo.count());
            return m;
        }
    }
}
