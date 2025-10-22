package ticket.booking.services;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ticket.booking.entities.Ticket;
import ticket.booking.entities.Train;
import ticket.booking.entities.User;
import ticket.booking.util.UserServiceUtil;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.stream.IntStream;

public class UserBookingService
{
    private User user;
    private List<User> userList;
    private List<Ticket> ticketList;
    private ObjectMapper objectMapper =new ObjectMapper();
    private static final String USER_FILE_PATH="D:\\IRCTC\\app\\src\\main\\java\\ticket\\booking\\localDb\\users.json";

    public UserBookingService() throws IOException{
        loadUsersfromfile();
    }

    public void loadUsersfromfile() throws IOException{
        File usersFile=new File(USER_FILE_PATH);
        userList =objectMapper.readValue(usersFile, new TypeReference<List<User>>() {});
    }

    public void loadTicketsfromfile() throws IOException{
        File ticketsFile=new File(USER_FILE_PATH);
    }

    public UserBookingService(User user1) throws IOException {
        loadUsersfromfile();
    }


    public Boolean signUp(User user1){
        try{
            this.userList.add(user1);
            saveUserListToFile();
            return Boolean.TRUE;
        }
        catch(IOException e){
            return Boolean.FALSE;
        }
    }

    public Boolean logIn(User user1){
        Optional<User> foundUser=userList.stream().filter(
                user ->{
                    return user1.getName().equals(user.getName()) && UserServiceUtil.checkPassword(user.getPassword(), UserServiceUtil.hashPassword(user1.getPassword()));
                }).findFirst();
        if(foundUser.isPresent()){
            this.user=foundUser.get();
        }

        return foundUser.isPresent();
    }

    public void saveUserListToFile() throws IOException
    {
        File usersFile=new File(USER_FILE_PATH);
        objectMapper.writeValue(usersFile,userList);

    }

    public void fetchBookings(){
        Optional<User> fetchedUser=userList.stream().filter(
                user1 ->{
                    return user1.getName().equals(user.getName()) && UserServiceUtil.checkPassword(user.getPassword(), UserServiceUtil.hashPassword(user1.getPassword()));

                }
        ).findFirst();
        if (fetchedUser.isPresent()){
            fetchedUser.get().printTickets();
        }
        else{
            System.out.println("User not found");
        }
    }

    public List<Train> getTrains(String source, String destination) throws IOException{

            TrainService trainService = new TrainService();
            return trainService.searchTrains(source,destination);

    }

    public List<List<Integer>> fetchSeats(Train train){
        return train.getSeats();
    }

    public void saveTickets(String source,String destination, String dateOfTravel,Train train) throws IOException
    {
       List<Ticket> ticketList1 = this.user.getTicketsBooked();
       if(Objects.isNull(ticketList1)){
            ticketList1 = new ArrayList<>();
        }
        ticketList1.add(new Ticket(UUID.randomUUID().toString(),user.getUserId(),source,destination,dateOfTravel,train));
        user.setTicketsBooked(ticketList1);
        updateUserToList(user);
    }

    public void updateUserToList(User updatedUser) throws IOException{
        OptionalInt index = IntStream.range(0, userList.size()).filter(i -> userList.get(i).getUserId().equalsIgnoreCase(updatedUser.getUserId())).findFirst();
        if(index.isPresent()){
            userList.set(index.getAsInt(), updatedUser);
            saveUserListToFile();
        }

    }

    public Boolean bookTrainSeat(Train train, int row, int seat){
        try{
            TrainService trainService=new TrainService();
            List<List<Integer>> seats =train.getSeats();
            if(row >= 0 && row < seats.size() && seat>=0 && seat < seats.get(row).size()){
                if(seats.get(row).get(seat) == 0){
                    seats.get(row).set(seat,1);
                    train.setSeats(seats);
                    trainService.addTrain(train);
                    return true;
                }
                else {
                    return false;
                }
            }
            else {
                return false;
            }
        }
        catch(IOException ex){
            System.out.println("-----------------error_________________");
        }
        return Boolean.FALSE;
    }
}
