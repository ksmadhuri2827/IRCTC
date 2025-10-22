package ticket.booking.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ticket.booking.entities.Train;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.Collectors;
import java.util.stream.IntStream;



public class TrainService {

    private Train train;
    private List<Train> trainList;
    private ObjectMapper objectMapper=new ObjectMapper();

    private static final String TRAIN_FILE_PATH="D:\\IRCTC\\app\\src\\main\\java\\ticket\\booking\\localDb\\trains.json";

    public TrainService() throws IOException{
        File trainsFile=new File(TRAIN_FILE_PATH);
        trainList=objectMapper.readValue(trainsFile, new TypeReference<List<Train>>(){});
    }

    public TrainService(Train train, List<Train> trainList) throws IOException {
        this.train=train;
        File trainsFile=new File(TRAIN_FILE_PATH);
        trainList=objectMapper.readValue(trainsFile, new TypeReference<List<Train>>(){});

    }

    public List<Train> searchTrains(String source, String destination){
        return trainList.stream().filter(train ->validTrain(train, source,destination)).collect(Collectors.toList());
    }

    private boolean validTrain(Train train, String source, String destination){
        List<String> stations=train.getStations();
        int sourceindex= stations.indexOf(source);
        int destinationindex=stations.indexOf(destination);
       return sourceindex!=-1 && destinationindex!=-1 && sourceindex<destinationindex;
    }

   public void addTrain(Train newTrain){
        Optional<Train> existingTrain = trainList.stream().filter(train -> train.getTrainId().equalsIgnoreCase(newTrain.getTrainId())).findFirst();
        if(existingTrain.isPresent()){
            updateTrain(newTrain);
        }
        else{
            trainList.add(newTrain);
            saveTrainListToFile();
        }
   }
   public void updateTrain(Train updatedTrain){
        OptionalInt index = IntStream.range(0, trainList.size()).filter(i -> trainList.get(i).getTrainId().equalsIgnoreCase(updatedTrain.getTrainId())).findFirst();
        if(index.isPresent()){
            trainList.set(index.getAsInt(), updatedTrain);
            saveTrainListToFile();
        }
        else{
            addTrain(updatedTrain);
        }
   }

   private void saveTrainListToFile(){
        try{
            objectMapper.writeValue(new File(TRAIN_FILE_PATH), trainList);
        } catch(IOException e){
            System.out.println("cannot save trainList to file");
        }
   }

}
