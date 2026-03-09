
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class Week01_02{

    /* -----------------------------
       1. Username Availability
    ----------------------------- */
    static class UsernameChecker {
        Map<String,Integer> users = new HashMap<>();
        Map<String,Integer> attempts = new HashMap<>();

        boolean checkAvailability(String name){
            attempts.put(name, attempts.getOrDefault(name,0)+1);
            return !users.containsKey(name);
        }

        List<String> suggest(String name){
            List<String> s = new ArrayList<>();
            int i=1;
            while(s.size()<3){
                String candidate = name+i;
                if(!users.containsKey(candidate))
                    s.add(candidate);
                i++;
            }
            return s;
        }
    }

    /* -----------------------------
       2. Flash Sale Inventory
    ----------------------------- */
    static class InventoryManager{
        Map<String,Integer> stock = new ConcurrentHashMap<>();
        Queue<Integer> waitingList = new LinkedList<>();

        synchronized String purchase(String product,int userId){
            int available = stock.getOrDefault(product,0);
            if(available>0){
                stock.put(product, available-1);
                return "Purchase success";
            }
            waitingList.add(userId);
            return "Added to waiting list";
        }
    }

    /* -----------------------------
       3. DNS Cache
    ----------------------------- */
    static class DNSCache{

        static class Entry{
            String ip;
            long expiry;

            Entry(String ip,long ttl){
                this.ip = ip;
                expiry = System.currentTimeMillis()+ttl*1000;
            }
        }

        Map<String,Entry> cache = new HashMap<>();

        String resolve(String domain){
            if(cache.containsKey(domain)){
                Entry e = cache.get(domain);
                if(System.currentTimeMillis()<e.expiry)
                    return "Cache HIT -> "+e.ip;
                cache.remove(domain);
            }

            String ip="8.8.8.8";
            cache.put(domain,new Entry(ip,300));
            return "Cache MISS -> "+ip;
        }
    }

    /* -----------------------------
       4. Plagiarism Detector
    ----------------------------- */
    static class PlagiarismDetector{

        Map<String,Set<String>> index = new HashMap<>();

        void addDocument(String id,String text){
            String[] words=text.split(" ");
            for(int i=0;i<words.length-4;i++){
                String gram=String.join(" ",
                        words[i],words[i+1],words[i+2],words[i+3],words[i+4]);

                index.putIfAbsent(gram,new HashSet<>());
                index.get(gram).add(id);
            }
        }

        int matchCount(String text){
            String[] words=text.split(" ");
            int count=0;

            for(int i=0;i<words.length-4;i++){
                String gram=String.join(" ",
                        words[i],words[i+1],words[i+2],words[i+3],words[i+4]);

                if(index.containsKey(gram))
                    count++;
            }

            return count;
        }
    }

    /* -----------------------------
       5. Analytics Dashboard
    ----------------------------- */
    static class Analytics{

        Map<String,Integer> pageViews=new HashMap<>();
        Map<String,Set<String>> visitors=new HashMap<>();

        void process(String url,String user){
            pageViews.put(url,pageViews.getOrDefault(url,0)+1);

            visitors.putIfAbsent(url,new HashSet<>());
            visitors.get(url).add(user);
        }
    }

    /* -----------------------------
       6. Rate Limiter
    ----------------------------- */
    static class TokenBucket{

        int tokens;
        int maxTokens;
        long lastRefill;

        TokenBucket(int limit){
            maxTokens=limit;
            tokens=limit;
            lastRefill=System.currentTimeMillis();
        }

        boolean allow(){
            long now=System.currentTimeMillis();

            if(now-lastRefill>3600000){
                tokens=maxTokens;
                lastRefill=now;
            }

            if(tokens>0){
                tokens--;
                return true;
            }
            return false;
        }
    }

    /* -----------------------------
       7. Autocomplete
    ----------------------------- */
    static class Autocomplete{

        Map<String,Integer> freq=new HashMap<>();

        void addQuery(String q){
            freq.put(q,freq.getOrDefault(q,0)+1);
        }

        List<String> search(String prefix){

            PriorityQueue<String> pq =
                    new PriorityQueue<>((a,b)->freq.get(b)-freq.get(a));

            for(String q:freq.keySet()){
                if(q.startsWith(prefix))
                    pq.add(q);
            }

            List<String> res=new ArrayList<>();
            for(int i=0;i<10 && !pq.isEmpty();i++)
                res.add(pq.poll());

            return res;
        }
    }

    /* -----------------------------
       8. Parking Lot
    ----------------------------- */
    static class ParkingLot{

        String[] table=new String[20];

        int hash(String plate){
            return Math.abs(plate.hashCode())%table.length;
        }

        int park(String plate){

            int index=hash(plate);

            while(table[index]!=null)
                index=(index+1)%table.length;

            table[index]=plate;
            return index;
        }
    }

    /* -----------------------------
       9. Two Sum
    ----------------------------- */
    static int[] twoSum(int[] nums,int target){

        Map<Integer,Integer> map=new HashMap<>();

        for(int i=0;i<nums.length;i++){
            int comp=target-nums[i];

            if(map.containsKey(comp))
                return new int[]{map.get(comp),i};

            map.put(nums[i],i);
        }

        return null;
    }

    /* -----------------------------
       10. Multi Level Cache
    ----------------------------- */
    static class MultiCache{

        LinkedHashMap<String,String> L1 =
                new LinkedHashMap<>(5,0.75f,true);

        Map<String,String> L2=new HashMap<>();

        String get(String id){

            if(L1.containsKey(id)){
                return "L1 HIT "+L1.get(id);
            }

            if(L2.containsKey(id)){
                String v=L2.get(id);
                L1.put(id,v);
                return "L2 HIT -> promoted";
            }

            String db="VideoData";
            L2.put(id,db);
            return "DB HIT";
        }
    }

    /* -----------------------------
       MAIN METHOD (RUN TESTS)
    ----------------------------- */
    public static void main(String[] args){

        System.out.println("----1 Username Checker----");
        UsernameChecker uc=new UsernameChecker();
        System.out.println(uc.checkAvailability("john"));
        System.out.println(uc.suggest("john"));

        System.out.println("\n----2 Inventory----");
        InventoryManager im=new InventoryManager();
        im.stock.put("IPHONE",2);
        System.out.println(im.purchase("IPHONE",1));
        System.out.println(im.purchase("IPHONE",2));
        System.out.println(im.purchase("IPHONE",3));

        System.out.println("\n----3 DNS Cache----");
        DNSCache dns=new DNSCache();
        System.out.println(dns.resolve("google.com"));
        System.out.println(dns.resolve("google.com"));

        System.out.println("\n----4 Plagiarism----");
        PlagiarismDetector pd=new PlagiarismDetector();
        pd.addDocument("doc1","machine learning is very powerful technology today");
        System.out.println("Matches:"+pd.matchCount("machine learning is very powerful tool"));

        System.out.println("\n----5 Analytics----");
        Analytics an=new Analytics();
        an.process("/home","u1");
        an.process("/home","u2");
        System.out.println(an.pageViews);

        System.out.println("\n----6 Rate Limiter----");
        TokenBucket tb=new TokenBucket(3);
        System.out.println(tb.allow());
        System.out.println(tb.allow());
        System.out.println(tb.allow());
        System.out.println(tb.allow());

        System.out.println("\n----7 Autocomplete----");
        Autocomplete ac=new Autocomplete();
        ac.addQuery("java tutorial");
        ac.addQuery("java download");
        ac.addQuery("javascript");
        System.out.println(ac.search("jav"));

        System.out.println("\n----8 Parking----");
        ParkingLot pl=new ParkingLot();
        System.out.println("Parked at:"+pl.park("ABC123"));

        System.out.println("\n----9 Two Sum----");
        int[] nums={2,7,11,15};
        System.out.println(Arrays.toString(twoSum(nums,9)));

        System.out.println("\n----10 Cache----");
        MultiCache mc=new MultiCache();
        System.out.println(mc.get("video1"));
        System.out.println(mc.get("video1"));

    }
}
