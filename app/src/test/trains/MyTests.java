package trains;

import org.junit.jupiter.api.Test;

import trainsim.exceptions.InvalidRouteException;
import trainsim.response.models.LoadInfoResponse;
import trainsim.response.models.StationInfoResponse;
import trainsim.response.models.TrackInfoResponse;
import trainsim.response.models.TrainInfoResponse;
import trainsim.trains.TrainsController;
import trainsim.utils.Position;
import trainsim.utils.TrackType;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static trains.TestHelpers.assertListAreEqualIgnoringOrder;

public class MyTests {
    private static final int PASSENGER_STATION_MAX_TRAINS = 4;
    private static final int FREIGHT_STATION_MAX_TRAINS = 3;
    private static final int CENTRAL_STATION_MAX_TRAINS = 8;
    private static final int SUPPLY_STATION_MAX_TRAINS = 6;
    private static final int NORMAL_TRACK_DURABILITY = 10;
    private static final int COMMUTER_TRAIN_MAX_PASSENGERS = 50;
    private static final double MIN_COORDINATE = 0.0;
    private static final double MAX_COORDINATE = 200.0;
    private static final List<String> STATION_TYPES = List.of("PassengerStation", "FreightStation", "CentralStation",
            "SupplyStation");
    private static final List<String> TRAIN_TYPES = List.of("CommuterTrain", "FreightTrain", "MaglevTrain");

    // Task A: stations

    @Test
    public void testCreatePassengerStation() {
        TrainsController controller = new TrainsController();

        controller.createStation("station1", "PassengerStation", 5.0, 7.5);

        assertEquals(new StationInfoResponse("station1", "PassengerStation", new Position(5.0, 7.5)),
                controller.getStationInfo("station1"));
    }

    @Test
    public void testCreateFreightStation() {
        TrainsController controller = new TrainsController();

        controller.createStation("station1", "FreightStation", 12.0, 3.0);

        assertEquals(new StationInfoResponse("station1", "FreightStation", new Position(12.0, 3.0)),
                controller.getStationInfo("station1"));
    }

    @Test
    public void testCreateCentralStation() {
        TrainsController controller = new TrainsController();

        controller.createStation("station1", "CentralStation", 50.0, 60.0);

        assertEquals(new StationInfoResponse("station1", "CentralStation", new Position(50.0, 60.0)),
                controller.getStationInfo("station1"));
    }

    @Test
    public void testCreateSupplyStation() {
        TrainsController controller = new TrainsController();

        controller.createStation("station1", "SupplyStation", 99.9, 0.1);

        assertEquals(new StationInfoResponse("station1", "SupplyStation", new Position(99.9, 0.1)),
                controller.getStationInfo("station1"));
    }

    @Test
    public void testStationHasNoTrainsOnCreation() {
        TrainsController controller = new TrainsController();

        controller.createStation("station1", "CentralStation", 1.0, 1.0);

        assertEquals(List.of(), controller.getStationInfo("station1").getTrains());
    }

    @Test
    public void testCreateStationAtMinimumPosition() {
        TrainsController controller = new TrainsController();

        controller.createStation("station1", "PassengerStation", MIN_COORDINATE, MIN_COORDINATE);

        assertEquals(new StationInfoResponse("station1", "PassengerStation",
                new Position(MIN_COORDINATE, MIN_COORDINATE)), controller.getStationInfo("station1"));
    }

    @Test
    public void testCreateStationAtMaximumPosition() {
        TrainsController controller = new TrainsController();

        controller.createStation("station1", "PassengerStation", MAX_COORDINATE, MAX_COORDINATE);

        assertEquals(new StationInfoResponse("station1", "PassengerStation",
                new Position(MAX_COORDINATE, MAX_COORDINATE)), controller.getStationInfo("station1"));
    }

    @Test
    public void testListStationIdsReturnsEveryStation() {
        TrainsController controller = new TrainsController();

        controller.createStation("s1", "PassengerStation", 1.0, 1.0);
        controller.createStation("s2", "FreightStation", 2.0, 2.0);
        controller.createStation("s3", "CentralStation", 3.0, 3.0);
        controller.createStation("s4", "SupplyStation", 4.0, 4.0);

        assertListAreEqualIgnoringOrder(List.of("s1", "s2", "s3", "s4"), controller.listStationIds());
    }

    // Task A: station train limits

    @Test
    public void testPassengerStationDocksFourTrains() {
        assertStationDocksTrains("PassengerStation", PASSENGER_STATION_MAX_TRAINS);
    }

    @Test
    public void testFreightStationDocksThreeTrains() {
        assertStationDocksTrains("FreightStation", FREIGHT_STATION_MAX_TRAINS);
    }

    @Test
    public void testCentralStationDocksEightTrains() {
        assertStationDocksTrains("CentralStation", CENTRAL_STATION_MAX_TRAINS);
    }

    @Test
    public void testSupplyStationDocksSixTrains() {
        assertStationDocksTrains("SupplyStation", SUPPLY_STATION_MAX_TRAINS);
    }

    // Task A: tracks

    @Test
    public void testCreateTrackIsNormal() {
        TrainsController controller = createControllerWithTwoStations();

        controller.createTrack("t1-2", "s1", "s2");

        assertEquals(TrackType.NORMAL, controller.getTrackInfo("t1-2").getType());
    }

    @Test
    public void testCreateTrackHasFullDurability() {
        TrainsController controller = createControllerWithTwoStations();

        controller.createTrack("t1-2", "s1", "s2");

        assertEquals(NORMAL_TRACK_DURABILITY, controller.getTrackInfo("t1-2").getDurability());
    }

    @Test
    public void testTrackReportsFromAndToAsCreated() {
        TrainsController controller = createControllerWithTwoStations();

        controller.createTrack("t1-2", "s1", "s2");

        // TrackInfoResponse.equals ignores the from/to order, so check the getters.
        TrackInfoResponse track = controller.getTrackInfo("t1-2");
        assertEquals("s1", track.getFromStationId());
        assertEquals("s2", track.getToStationId());
    }

    @Test
    public void testTrackCreatedInReverseOrderReportsAsCreated() {
        TrainsController controller = createControllerWithTwoStations();

        controller.createTrack("t2-1", "s2", "s1");

        TrackInfoResponse track = controller.getTrackInfo("t2-1");
        assertEquals("s2", track.getFromStationId());
        assertEquals("s1", track.getToStationId());
    }

    @Test
    public void testListTrackIdsReturnsEveryTrack() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "PassengerStation", 1.0, 1.0);
        controller.createStation("s2", "FreightStation", 2.0, 2.0);
        controller.createStation("s3", "CentralStation", 3.0, 3.0);

        controller.createTrack("t1-2", "s1", "s2");
        controller.createTrack("t2-3", "s2", "s3");
        controller.createTrack("t3-1", "s3", "s1");

        assertListAreEqualIgnoringOrder(List.of("t1-2", "t2-3", "t3-1"), controller.listTrackIds());
    }

    @Test
    public void testCreateTrackBetweenAnyStationTypes() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "PassengerStation", 1.0, 1.0);
        controller.createStation("s2", "CentralStation", 2.0, 2.0);

        controller.createTrack("t1-2", "s1", "s2");

        assertEquals(new TrackInfoResponse("t1-2", "s1", "s2", TrackType.NORMAL, NORMAL_TRACK_DURABILITY),
                controller.getTrackInfo("t1-2"));
    }

    // Task A: empty controller

    @Test
    public void testNewControllerHasNoEntities() {
        TrainsController controller = new TrainsController();

        assertEquals(List.of(), controller.listStationIds());
        assertEquals(List.of(), controller.listTrackIds());
        assertEquals(List.of(), controller.listTrainIds());
    }

    // Task A: trains

    @Test
    public void testCreateCommuterTrain() {
        TrainsController controller = createControllerWithLinearNetwork();

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CommuterTrain", "s1", List.of("s1", "s2", "s3"));
        });

        assertEquals(new TrainInfoResponse("train1", "s1", "CommuterTrain", new Position(0.0, 0.0)),
                controller.getTrainInfo("train1"));
    }

    @Test
    public void testCreateFreightTrain() {
        TrainsController controller = createControllerWithLinearNetwork();

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "FreightTrain", "s1", List.of("s1", "s2", "s3"));
        });

        assertEquals(new TrainInfoResponse("train1", "s1", "FreightTrain", new Position(0.0, 0.0)),
                controller.getTrainInfo("train1"));
    }

    @Test
    public void testCreateMaglevTrain() {
        TrainsController controller = createControllerWithLinearNetwork();

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "MaglevTrain", "s1", List.of("s1", "s2", "s3"));
        });

        assertEquals(new TrainInfoResponse("train1", "s1", "MaglevTrain", new Position(0.0, 0.0)),
                controller.getTrainInfo("train1"));
    }

    @Test
    public void testTrainStartsAtMiddleOfRoute() {
        TrainsController controller = createControllerWithLinearNetwork();

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CommuterTrain", "s2", List.of("s1", "s2", "s3"));
        });

        assertEquals(new TrainInfoResponse("train1", "s2", "CommuterTrain", new Position(10.0, 0.0)),
                controller.getTrainInfo("train1"));
    }

    @Test
    public void testTrainStartsAtEndOfRoute() {
        TrainsController controller = createControllerWithLinearNetwork();

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CommuterTrain", "s3", List.of("s1", "s2", "s3"));
        });

        assertEquals(new TrainInfoResponse("train1", "s3", "CommuterTrain", new Position(10.0, 10.0)),
                controller.getTrainInfo("train1"));
    }

    @Test
    public void testStationInfoIncludesDockedTrain() {
        TrainsController controller = createControllerWithLinearNetwork();

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CommuterTrain", "s2", List.of("s1", "s2", "s3"));
        });

        TrainInfoResponse train = new TrainInfoResponse("train1", "s2", "CommuterTrain", new Position(10.0, 0.0));
        assertEquals(new StationInfoResponse("s2", "CentralStation", new Position(10.0, 0.0), List.of(train)),
                controller.getStationInfo("s2"));
    }

    @Test
    public void testTrainIsOnlyDockedAtStartStation() {
        TrainsController controller = createControllerWithLinearNetwork();

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CommuterTrain", "s2", List.of("s1", "s2", "s3"));
        });

        assertEquals(List.of(), controller.getStationInfo("s1").getTrains());
        assertEquals(List.of(), controller.getStationInfo("s3").getTrains());
    }

    @Test
    public void testStationDocksTrainsOfEveryType() {
        TrainsController controller = createControllerWithLinearNetwork();

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CommuterTrain", "s1", List.of("s1", "s2", "s3"));
            controller.createTrain("train2", "FreightTrain", "s1", List.of("s1", "s2", "s3"));
            controller.createTrain("train3", "MaglevTrain", "s1", List.of("s1", "s2", "s3"));
        });

        List<TrainInfoResponse> expectedTrains = List.of(
                new TrainInfoResponse("train1", "s1", "CommuterTrain", new Position(0.0, 0.0)),
                new TrainInfoResponse("train2", "s1", "FreightTrain", new Position(0.0, 0.0)),
                new TrainInfoResponse("train3", "s1", "MaglevTrain", new Position(0.0, 0.0)));
        assertListAreEqualIgnoringOrder(expectedTrains, controller.getStationInfo("s1").getTrains());
    }

    @Test
    public void testListTrainIdsReturnsEveryTrain() {
        TrainsController controller = createControllerWithLinearNetwork();

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CommuterTrain", "s1", List.of("s1", "s2", "s3"));
            controller.createTrain("train2", "FreightTrain", "s2", List.of("s1", "s2", "s3"));
            controller.createTrain("train3", "MaglevTrain", "s3", List.of("s1", "s2", "s3"));
        });

        assertListAreEqualIgnoringOrder(List.of("train1", "train2", "train3"), controller.listTrainIds());
    }

    // Task A: routes

    @Test
    public void testLinearRouteWithTwoStationsIsValid() {
        TrainsController controller = createControllerWithLinearNetwork();

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CommuterTrain", "s1", List.of("s1", "s2"));
        });
    }

    @Test
    public void testLinearRouteAgainstTrackDirectionIsValid() {
        TrainsController controller = createControllerWithLinearNetwork();

        // The tracks were created s1 -> s2 -> s3, but tracks are bidirectional.
        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CommuterTrain", "s3", List.of("s3", "s2", "s1"));
        });
    }

    @Test
    public void testLinearRouteInsideCyclicalNetworkIsValid() {
        TrainsController controller = createControllerWithCyclicalNetwork();

        // s1 and s3 have no track between them, so this part of the loop is linear.
        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CommuterTrain", "s1", List.of("s1", "s2", "s3"));
        });
    }

    @Test
    public void testCommuterTrainOnCyclicalRouteThrows() {
        TrainsController controller = createControllerWithCyclicalNetwork();

        assertThrows(InvalidRouteException.class, () -> {
            controller.createTrain("train1", "CommuterTrain", "s1", List.of("s1", "s2", "s3", "s4"));
        });
    }

    @Test
    public void testFreightTrainOnCyclicalRouteThrows() {
        TrainsController controller = createControllerWithCyclicalNetwork();

        assertThrows(InvalidRouteException.class, () -> {
            controller.createTrain("train1", "FreightTrain", "s1", List.of("s1", "s2", "s3", "s4"));
        });
    }

    @Test
    public void testMaglevTrainOnCyclicalRouteIsValid() {
        TrainsController controller = createControllerWithCyclicalNetwork();

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "MaglevTrain", "s3", List.of("s1", "s2", "s3", "s4"));
        });

        assertEquals(new TrainInfoResponse("train1", "s3", "MaglevTrain", new Position(10.0, 10.0)),
                controller.getTrainInfo("train1"));
    }

    @Test
    public void testCyclicalRouteWithThreeStationsIsCyclical() {
        TrainsController controller = createControllerWithTriangleNetwork();

        // Three stations is the smallest cyclical route, so only a maglev may run it.
        assertThrows(InvalidRouteException.class, () -> {
            controller.createTrain("train1", "CommuterTrain", "s1", List.of("s1", "s2", "s3"));
        });
        assertDoesNotThrow(() -> {
            controller.createTrain("train2", "MaglevTrain", "s1", List.of("s1", "s2", "s3"));
        });
    }

    @Test
    public void testFreightTrainOnThreeStationCyclicalRouteThrows() {
        TrainsController controller = createControllerWithTriangleNetwork();

        assertThrows(InvalidRouteException.class, () -> {
            controller.createTrain("train1", "FreightTrain", "s1", List.of("s1", "s2", "s3"));
        });
    }

    @Test
    public void testCommuterTrainOnFiveStationCyclicalRouteThrows() {
        TrainsController controller = createControllerWithLinearNetwork();
        controller.createStation("s5", "CentralStation", 5.0, 20.0);
        controller.createTrack("t4-5", "s4", "s5");
        controller.createTrack("t5-1", "s5", "s1");

        assertThrows(InvalidRouteException.class, () -> {
            controller.createTrain("train1", "CommuterTrain", "s1", List.of("s1", "s2", "s3", "s4", "s5"));
        });
    }

    @Test
    public void testEveryTrainTypeRunsTwoStationLinearRoute() {
        for (String trainType : TRAIN_TYPES) {
            TrainsController controller = createControllerWithLinearNetwork();

            assertDoesNotThrow(() -> {
                controller.createTrain("train1", trainType, "s1", List.of("s1", "s2"));
            });
        }
    }

    @Test
    public void testEveryTrainTypeRunsFourStationLinearRoute() {
        for (String trainType : TRAIN_TYPES) {
            TrainsController controller = createControllerWithLinearNetwork();

            assertDoesNotThrow(() -> {
                controller.createTrain("train1", trainType, "s1", List.of("s1", "s2", "s3", "s4"));
            });
        }
    }

    @Test
    public void testLinearRouteWithExtraInnerTrackIsValid() {
        TrainsController controller = createControllerWithLinearNetwork();
        controller.createTrack("t1-3", "s1", "s3");

        // Only a track between the first and last station makes a route cyclical.
        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CommuterTrain", "s1", List.of("s1", "s2", "s3", "s4"));
        });
    }

    @Test
    public void testRouteOverTrackCreatedInReverseIsValid() {
        TrainsController controller = createControllerWithTwoStations();
        controller.createTrack("t2-1", "s2", "s1");

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CommuterTrain", "s1", List.of("s1", "s2"));
        });
    }

    @Test
    public void testMaglevTrainStartsAtFirstStationOfCyclicalRoute() {
        TrainsController controller = createControllerWithCyclicalNetwork();

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "MaglevTrain", "s1", List.of("s1", "s2", "s3", "s4"));
        });

        assertEquals(new TrainInfoResponse("train1", "s1", "MaglevTrain", new Position(0.0, 0.0)),
                controller.getTrainInfo("train1"));
    }

    @Test
    public void testMaglevTrainStartsAtLastStationOfCyclicalRoute() {
        TrainsController controller = createControllerWithCyclicalNetwork();

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "MaglevTrain", "s4", List.of("s1", "s2", "s3", "s4"));
        });

        assertEquals(new TrainInfoResponse("train1", "s4", "MaglevTrain", new Position(0.0, 10.0)),
                controller.getTrainInfo("train1"));
    }

    @Test
    public void testRouteShapeIsDecidedWhenTrainIsCreated() {
        TrainsController controller = createControllerWithLinearNetwork();
        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CommuterTrain", "s1", List.of("s1", "s2", "s3"));
        });

        // Closing the loop afterwards makes the same station list cyclical.
        controller.createTrack("t3-1", "s3", "s1");

        assertThrows(InvalidRouteException.class, () -> {
            controller.createTrain("train2", "CommuterTrain", "s1", List.of("s1", "s2", "s3"));
        });
    }

    // Task A: a rejected train leaves no trace

    @Test
    public void testRejectedTrainIsNotListed() {
        TrainsController controller = createControllerWithCyclicalNetwork();

        assertThrows(InvalidRouteException.class, () -> {
            controller.createTrain("train1", "CommuterTrain", "s1", List.of("s1", "s2", "s3", "s4"));
        });

        assertFalse(controller.listTrainIds().contains("train1"));
    }

    @Test
    public void testRejectedTrainIsNotDocked() {
        TrainsController controller = createControllerWithCyclicalNetwork();

        assertThrows(InvalidRouteException.class, () -> {
            controller.createTrain("train1", "CommuterTrain", "s1", List.of("s1", "s2", "s3", "s4"));
        });

        assertEquals(List.of(), controller.getStationInfo("s1").getTrains());
    }

    @Test
    public void testTrainIdCanBeUsedAfterRejection() {
        TrainsController controller = createControllerWithCyclicalNetwork();
        assertThrows(InvalidRouteException.class, () -> {
            controller.createTrain("train1", "CommuterTrain", "s1", List.of("s1", "s2", "s3", "s4"));
        });

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CommuterTrain", "s1", List.of("s1", "s2", "s3"));
        });

        assertEquals(new TrainInfoResponse("train1", "s1", "CommuterTrain", new Position(0.0, 0.0)),
                controller.getTrainInfo("train1"));
    }

    // Task A: more station cases

    @Test
    public void testCreateStationAtDecimalPosition() {
        TrainsController controller = new TrainsController();

        controller.createStation("station1", "PassengerStation", 1.5, 2.25);

        // Position.equals allows a 0.01 tolerance, so compare the coordinates directly.
        Position position = controller.getStationInfo("station1").getPosition();
        assertEquals(1.5, position.getX());
        assertEquals(2.25, position.getY());
    }

    @Test
    public void testStationsMayShareOneCoordinate() {
        TrainsController controller = new TrainsController();

        controller.createStation("s1", "PassengerStation", 5.0, 1.0);
        controller.createStation("s2", "PassengerStation", 5.0, 9.0);
        controller.createStation("s3", "PassengerStation", 9.0, 1.0);

        assertEquals(new Position(5.0, 1.0), controller.getStationInfo("s1").getPosition());
        assertEquals(new Position(5.0, 9.0), controller.getStationInfo("s2").getPosition());
        assertEquals(new Position(9.0, 1.0), controller.getStationInfo("s3").getPosition());
    }

    @Test
    public void testSimilarStationIdsAreDistinct() {
        TrainsController controller = new TrainsController();

        controller.createStation("1", "PassengerStation", 1.0, 1.0);
        controller.createStation("01", "FreightStation", 2.0, 2.0);
        controller.createStation("S1", "SupplyStation", 3.0, 3.0);

        assertListAreEqualIgnoringOrder(List.of("1", "01", "S1"), controller.listStationIds());
        assertEquals(new StationInfoResponse("1", "PassengerStation", new Position(1.0, 1.0)),
                controller.getStationInfo("1"));
        assertEquals(new StationInfoResponse("01", "FreightStation", new Position(2.0, 2.0)),
                controller.getStationInfo("01"));
        assertEquals(new StationInfoResponse("S1", "SupplyStation", new Position(3.0, 3.0)),
                controller.getStationInfo("S1"));
    }

    @Test
    public void testStationWithNoTracksIsValid() {
        TrainsController controller = createControllerWithTwoStations();
        controller.createStation("s3", "CentralStation", 20.0, 20.0);

        controller.createTrack("t1-2", "s1", "s2");

        assertEquals(new StationInfoResponse("s3", "CentralStation", new Position(20.0, 20.0)),
                controller.getStationInfo("s3"));
    }

    // Task A: info responses are snapshots

    @Test
    public void testStationInfoIsSnapshot() {
        TrainsController controller = createControllerWithLinearNetwork();
        StationInfoResponse before = controller.getStationInfo("s1");

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CommuterTrain", "s1", List.of("s1", "s2"));
        });

        assertEquals(List.of(), before.getTrains());
    }

    @Test
    public void testChangingStationInfoDoesNotChangeStation() {
        TrainsController controller = createControllerWithLinearNetwork();
        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CommuterTrain", "s1", List.of("s1", "s2"));
        });

        controller.getStationInfo("s1").getTrains().clear();

        assertEquals(1, controller.getStationInfo("s1").getTrains().size());
    }

    // Task A: more track cases

    @Test
    public void testCreateTrackBetweenEveryStationTypePair() {
        for (String fromType : STATION_TYPES) {
            for (String toType : STATION_TYPES) {
                TrainsController controller = new TrainsController();
                controller.createStation("s1", fromType, 1.0, 1.0);
                controller.createStation("s2", toType, 2.0, 2.0);

                controller.createTrack("t1-2", "s1", "s2");

                assertEquals(new TrackInfoResponse("t1-2", "s1", "s2", TrackType.NORMAL, NORMAL_TRACK_DURABILITY),
                        controller.getTrackInfo("t1-2"));
            }
        }
    }

    @Test
    public void testStationWithSeveralTracks() {
        TrainsController controller = new TrainsController();
        controller.createStation("hub", "CentralStation", 50.0, 50.0);
        controller.createStation("s1", "PassengerStation", 40.0, 50.0);
        controller.createStation("s2", "FreightStation", 60.0, 50.0);
        controller.createStation("s3", "SupplyStation", 50.0, 60.0);

        controller.createTrack("t1", "hub", "s1");
        controller.createTrack("t2", "s2", "hub");
        controller.createTrack("t3", "hub", "s3");

        assertListAreEqualIgnoringOrder(List.of("t1", "t2", "t3"), controller.listTrackIds());
        assertEquals("hub", controller.getTrackInfo("t1").getFromStationId());
        assertEquals("hub", controller.getTrackInfo("t2").getToStationId());
        assertEquals("hub", controller.getTrackInfo("t3").getFromStationId());
    }

    @Test
    public void testTrackUnchangedAfterTrainCreatedOnIt() {
        TrainsController controller = createControllerWithLinearNetwork();

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CommuterTrain", "s1", List.of("s1", "s2", "s3"));
        });

        TrackInfoResponse track = controller.getTrackInfo("t1-2");
        assertEquals(TrackType.NORMAL, track.getType());
        assertEquals(NORMAL_TRACK_DURABILITY, track.getDurability());
    }

    // Task A: more train cases

    @Test
    public void testEveryTrainTypeDocksAtEveryStationType() {
        for (String stationType : STATION_TYPES) {
            for (String trainType : TRAIN_TYPES) {
                TrainsController controller = new TrainsController();
                controller.createStation("s1", stationType, 1.0, 1.0);
                controller.createStation("s2", "SupplyStation", 10.0, 10.0);
                controller.createTrack("t1-2", "s1", "s2");

                assertDoesNotThrow(() -> {
                    controller.createTrain("train1", trainType, "s1", List.of("s1", "s2"));
                });

                TrainInfoResponse train = new TrainInfoResponse("train1", "s1", trainType, new Position(1.0, 1.0));
                assertEquals(new StationInfoResponse("s1", stationType, new Position(1.0, 1.0), List.of(train)),
                        controller.getStationInfo("s1"));
            }
        }
    }

    @Test
    public void testDockedTrainPositionMatchesStationExactly() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "PassengerStation", 19.6, 15.0);
        controller.createStation("s2", "PassengerStation", 30.0, 15.0);
        controller.createTrack("t1-2", "s1", "s2");

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CommuterTrain", "s1", List.of("s1", "s2"));
        });

        // Position.equals allows a 0.01 tolerance, so compare the coordinates directly.
        Position position = controller.getTrainInfo("train1").getPosition();
        assertEquals(19.6, position.getX());
        assertEquals(15.0, position.getY());
    }

    // Task A: whole-network scenarios

    @Test
    public void testSmallLinearNetwork() {
        TrainsController controller = createControllerWithLinearNetwork();

        assertDoesNotThrow(() -> {
            controller.createTrain("train1", "CommuterTrain", "s2", List.of("s1", "s2", "s3", "s4"));
        });

        assertListAreEqualIgnoringOrder(List.of("s1", "s2", "s3", "s4"), controller.listStationIds());
        assertListAreEqualIgnoringOrder(List.of("t1-2", "t2-3", "t3-4"), controller.listTrackIds());
        assertListAreEqualIgnoringOrder(List.of("train1"), controller.listTrainIds());

        TrainInfoResponse train = new TrainInfoResponse("train1", "s2", "CommuterTrain", new Position(10.0, 0.0));
        assertEquals(train, controller.getTrainInfo("train1"));
        assertEquals(new StationInfoResponse("s2", "CentralStation", new Position(10.0, 0.0), List.of(train)),
                controller.getStationInfo("s2"));
        assertEquals(new TrackInfoResponse("t2-3", "s2", "s3", TrackType.NORMAL, NORMAL_TRACK_DURABILITY),
                controller.getTrackInfo("t2-3"));
    }

    @Test
    public void testCreationOrderDoesNotChangeInfo() {
        TrainsController forwards = new TrainsController();
        forwards.createStation("s1", "PassengerStation", 0.0, 0.0);
        forwards.createStation("s2", "CentralStation", 10.0, 0.0);
        forwards.createStation("s3", "FreightStation", 10.0, 10.0);
        forwards.createTrack("t1-2", "s1", "s2");
        forwards.createTrack("t2-3", "s2", "s3");

        TrainsController backwards = new TrainsController();
        backwards.createStation("s3", "FreightStation", 10.0, 10.0);
        backwards.createStation("s2", "CentralStation", 10.0, 0.0);
        backwards.createStation("s1", "PassengerStation", 0.0, 0.0);
        backwards.createTrack("t2-3", "s2", "s3");
        backwards.createTrack("t1-2", "s1", "s2");

        assertDoesNotThrow(() -> {
            forwards.createTrain("train1", "CommuterTrain", "s2", List.of("s1", "s2", "s3"));
            forwards.createTrain("train2", "FreightTrain", "s2", List.of("s1", "s2", "s3"));
            backwards.createTrain("train2", "FreightTrain", "s2", List.of("s1", "s2", "s3"));
            backwards.createTrain("train1", "CommuterTrain", "s2", List.of("s1", "s2", "s3"));
        });

        assertListAreEqualIgnoringOrder(forwards.listStationIds(), backwards.listStationIds());
        assertListAreEqualIgnoringOrder(forwards.listTrackIds(), backwards.listTrackIds());
        assertListAreEqualIgnoringOrder(forwards.listTrainIds(), backwards.listTrainIds());
        assertEquals(forwards.getTrackInfo("t1-2"), backwards.getTrackInfo("t1-2"));
        assertEquals(forwards.getTrainInfo("train1"), backwards.getTrainInfo("train1"));
        assertListAreEqualIgnoringOrder(forwards.getStationInfo("s2").getTrains(),
                backwards.getStationInfo("s2").getTrains());
    }

    // Task B: movement

    @Test
    public void testCommuterTrainMovesTwoKmPerTick() {
        TrainsController controller = createControllerWithTrack("PassengerStation", 20.0);
        createTrain(controller, "train1", "CommuterTrain", "s1", List.of("s1", "s2"));

        controller.simulate();
        assertEquals(new Position(2.0, 0.0), controller.getTrainInfo("train1").getPosition());
        assertEquals("t1-2", controller.getTrainInfo("train1").getLocation());

        controller.simulate(2);
        assertEquals(new Position(6.0, 0.0), controller.getTrainInfo("train1").getPosition());
    }

    @Test
    public void testTrainStopsExactlyOnStation() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "PassengerStation", 0.0, 0.0);
        controller.createStation("s2", "PassengerStation", 19.0, 0.0);
        controller.createStation("s3", "PassengerStation", 40.0, 0.0);
        controller.createTrack("t1-2", "s1", "s2");
        controller.createTrack("t2-3", "s2", "s3");
        createTrain(controller, "train1", "CommuterTrain", "s1", List.of("s1", "s2", "s3"));

        controller.simulate(9);
        assertEquals(new Position(18.0, 0.0), controller.getTrainInfo("train1").getPosition());
        assertEquals("t1-2", controller.getTrainInfo("train1").getLocation());

        // Only 1 km is left, so the train stops at the station instead of travelling 2 km.
        controller.simulate();
        assertEquals(new Position(19.0, 0.0), controller.getTrainInfo("train1").getPosition());
        assertEquals("s2", controller.getTrainInfo("train1").getLocation());
    }

    @Test
    public void testTrainArrivesWhenDistanceEqualsSpeed() {
        TrainsController controller = createControllerWithTrack("PassengerStation", 2.0);
        createTrain(controller, "train1", "CommuterTrain", "s1", List.of("s1", "s2"));

        controller.simulate();

        assertEquals(new Position(2.0, 0.0), controller.getTrainInfo("train1").getPosition());
        assertEquals("s2", controller.getTrainInfo("train1").getLocation());
    }

    @Test
    public void testTrainArrivesWhenDistanceIsLessThanSpeed() {
        TrainsController controller = createControllerWithTrack("PassengerStation", 1.0);
        createTrain(controller, "train1", "CommuterTrain", "s1", List.of("s1", "s2"));

        controller.simulate();

        assertEquals(new Position(1.0, 0.0), controller.getTrainInfo("train1").getPosition());
        assertEquals("s2", controller.getTrainInfo("train1").getLocation());
    }

    @Test
    public void testTrainLeavesStationInfoWhenItDeparts() {
        TrainsController controller = createControllerWithTrack("PassengerStation", 20.0);
        createTrain(controller, "train1", "CommuterTrain", "s1", List.of("s1", "s2"));

        controller.simulate();

        assertEquals(List.of(), controller.getStationInfo("s1").getTrains());
    }

    @Test
    public void testTrainJoinsStationInfoWhenItArrives() {
        TrainsController controller = createControllerWithTrack("PassengerStation", 2.0);
        createTrain(controller, "train1", "CommuterTrain", "s1", List.of("s1", "s2"));

        controller.simulate();

        TrainInfoResponse train = new TrainInfoResponse("train1", "s2", "CommuterTrain", new Position(2.0, 0.0));
        assertEquals(List.of(train), controller.getStationInfo("s2").getTrains());
    }

    @Test
    public void testTrainReversesAtEndOfLinearRoute() {
        TrainsController controller = createControllerWithThreeStationLine();
        createTrain(controller, "train1", "CommuterTrain", "s2", List.of("s1", "s2", "s3"));

        controller.simulate();
        assertEquals("s3", controller.getTrainInfo("train1").getLocation());
        controller.simulate();
        assertEquals("s2", controller.getTrainInfo("train1").getLocation());
        controller.simulate();
        assertEquals("s1", controller.getTrainInfo("train1").getLocation());
        controller.simulate();
        assertEquals("s2", controller.getTrainInfo("train1").getLocation());
    }

    @Test
    public void testTrainStartingAtLastStationTravelsBack() {
        TrainsController controller = createControllerWithThreeStationLine();
        createTrain(controller, "train1", "CommuterTrain", "s3", List.of("s1", "s2", "s3"));

        controller.simulate();

        assertEquals("s2", controller.getTrainInfo("train1").getLocation());
    }

    @Test
    public void testMaglevWrapsAroundCyclicalRoute() {
        TrainsController controller = createControllerWithSquareLoop(6.0);
        createTrain(controller, "train1", "MaglevTrain", "s3", List.of("s1", "s2", "s3", "s4"));

        controller.simulate();
        assertEquals("s4", controller.getTrainInfo("train1").getLocation());
        controller.simulate();
        assertEquals("s1", controller.getTrainInfo("train1").getLocation());
        controller.simulate();
        assertEquals("s2", controller.getTrainInfo("train1").getLocation());
    }

    @Test
    public void testTrainMovesAlongBothAxes() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "PassengerStation", 0.0, 0.0);
        controller.createStation("s2", "PassengerStation", 30.0, 40.0);
        controller.createTrack("t1-2", "s1", "s2");
        createTrain(controller, "train1", "CommuterTrain", "s1", List.of("s1", "s2"));

        controller.simulate();

        // 2 km along a 3-4-5 line is 1.2 km across and 1.6 km up.
        assertEquals(new Position(1.2, 1.6), controller.getTrainInfo("train1").getPosition());
    }

    // Task B: full stations

    @Test
    public void testFullStationBlocksInboundTrain() {
        TrainsController controller = createControllerWithFullFreightStation();
        createTrain(controller, "a", "CommuterTrain", "s1", List.of("s1", "s2"));

        // "a" moves first, while "b", "c" and "d" still fill s2.
        controller.simulate();
        assertEquals("s1", controller.getTrainInfo("a").getLocation());
        assertEquals(new Position(0.0, 0.0), controller.getTrainInfo("a").getPosition());

        controller.simulate();
        assertEquals("s2", controller.getTrainInfo("a").getLocation());
    }

    @Test
    public void testStationFreedEarlierInTickAcceptsTrain() {
        TrainsController controller = createControllerWithFullFreightStation();
        createTrain(controller, "z", "CommuterTrain", "s1", List.of("s1", "s2"));

        // "b", "c" and "d" leave s2 before "z" takes its turn.
        controller.simulate();

        assertEquals("s2", controller.getTrainInfo("z").getLocation());
    }

    @Test
    public void testBlockedTrainWaitsOnTrack() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "CentralStation", 0.0, 0.0);
        controller.createStation("s2", "FreightStation", 3.0, 0.0);
        controller.createStation("s3", "CentralStation", 5.0, 0.0);
        controller.createTrack("t1-2", "s1", "s2");
        controller.createTrack("t2-3", "s2", "s3");
        createTrain(controller, "a", "CommuterTrain", "s1", List.of("s1", "s2"));
        createTrain(controller, "b", "CommuterTrain", "s3", List.of("s2", "s3"));
        createTrain(controller, "c", "CommuterTrain", "s3", List.of("s2", "s3"));
        createTrain(controller, "d", "CommuterTrain", "s3", List.of("s2", "s3"));

        // "a" is 1 km short of s2, and "b", "c" and "d" have filled it.
        controller.simulate();
        assertEquals(new Position(2.0, 0.0), controller.getTrainInfo("a").getPosition());

        controller.simulate();
        assertEquals(new Position(2.0, 0.0), controller.getTrainInfo("a").getPosition());
        assertEquals("t1-2", controller.getTrainInfo("a").getLocation());

        controller.simulate();
        assertEquals("s2", controller.getTrainInfo("a").getLocation());
    }

    // Task B: creating loads

    @Test
    public void testCreatePassengerAtPassengerStation() {
        TrainsController controller = createControllerWithTrack("PassengerStation", 10.0);

        controller.createPassenger("s1", "s2", "p1");

        assertEquals(List.of(new LoadInfoResponse("p1", "Passenger")), controller.getStationInfo("s1").getLoads());
    }

    @Test
    public void testCreatePassengerAtCentralStation() {
        TrainsController controller = createControllerWithTrack("CentralStation", 10.0);

        controller.createPassenger("s1", "s2", "p1");

        assertEquals(List.of(new LoadInfoResponse("p1", "Passenger")), controller.getStationInfo("s1").getLoads());
    }

    @Test
    public void testCreateFreightAtFreightStation() {
        TrainsController controller = createControllerWithTrack("FreightStation", 10.0);

        controller.createFreight("s1", "s2", "f1", 500);

        assertEquals(List.of(new LoadInfoResponse("f1", "Freight")), controller.getStationInfo("s1").getLoads());
    }

    @Test
    public void testCreateFreightAtCentralStation() {
        TrainsController controller = createControllerWithTrack("CentralStation", 10.0);

        controller.createFreight("s1", "s2", "f1", 500);

        assertEquals(List.of(new LoadInfoResponse("f1", "Freight")), controller.getStationInfo("s1").getLoads());
    }

    @Test
    public void testCreateRefrigeratedFreight() {
        TrainsController controller = createControllerWithTrack("FreightStation", 10.0);

        controller.createRefrigeratedFreight("s1", "s2", "r1", 500, 30);

        assertEquals(List.of(new LoadInfoResponse("r1", "RefrigeratedFreight")),
                controller.getStationInfo("s1").getLoads());
    }

    // Task B: boarding and unloading

    @Test
    public void testPassengerBoardsTrainGoingToDestination() {
        TrainsController controller = createControllerWithTrack("PassengerStation", 10.0);
        controller.createPassenger("s1", "s2", "p1");
        createTrain(controller, "train1", "CommuterTrain", "s1", List.of("s1", "s2"));

        controller.simulate();

        assertEquals(List.of(), controller.getStationInfo("s1").getLoads());
        assertEquals(List.of(new LoadInfoResponse("p1", "Passenger")), controller.getTrainInfo("train1").getLoads());
    }

    @Test
    public void testPassengerIsRemovedOnArrival() {
        TrainsController controller = createControllerWithTrack("PassengerStation", 10.0);
        controller.createPassenger("s1", "s2", "p1");
        createTrain(controller, "train1", "CommuterTrain", "s1", List.of("s1", "s2"));

        controller.simulate(5);

        assertEquals("s2", controller.getTrainInfo("train1").getLocation());
        assertEquals(List.of(), controller.getTrainInfo("train1").getLoads());
        assertEquals(List.of(), controller.getStationInfo("s2").getLoads());
    }

    @Test
    public void testPassengerDoesNotBoardTrainNotGoingToDestination() {
        TrainsController controller = createControllerWithTrack("PassengerStation", 10.0);
        controller.createStation("s3", "PassengerStation", 0.0, 10.0);
        controller.createTrack("t1-3", "s1", "s3");
        controller.createPassenger("s1", "s3", "p1");
        createTrain(controller, "train1", "CommuterTrain", "s1", List.of("s1", "s2"));

        controller.simulate();

        assertEquals(List.of(new LoadInfoResponse("p1", "Passenger")), controller.getStationInfo("s1").getLoads());
        assertEquals(List.of(), controller.getTrainInfo("train1").getLoads());
    }

    @Test
    public void testCommuterTrainDoesNotTakeFreight() {
        TrainsController controller = createControllerWithPassengerAndFreight();
        createTrain(controller, "train1", "CommuterTrain", "s1", List.of("s1", "s2"));

        controller.simulate();

        assertEquals(List.of(new LoadInfoResponse("p1", "Passenger")), controller.getTrainInfo("train1").getLoads());
        assertEquals(List.of(new LoadInfoResponse("f1", "Freight")), controller.getStationInfo("s1").getLoads());
    }

    @Test
    public void testFreightTrainDoesNotTakePassengers() {
        TrainsController controller = createControllerWithPassengerAndFreight();
        createTrain(controller, "train1", "FreightTrain", "s1", List.of("s1", "s2"));

        controller.simulate();

        assertEquals(List.of(new LoadInfoResponse("f1", "Freight")), controller.getTrainInfo("train1").getLoads());
        assertEquals(List.of(new LoadInfoResponse("p1", "Passenger")), controller.getStationInfo("s1").getLoads());
    }

    @Test
    public void testMaglevTrainTakesPassengersAndFreight() {
        TrainsController controller = createControllerWithPassengerAndFreight();
        createTrain(controller, "train1", "MaglevTrain", "s1", List.of("s1", "s2"));

        controller.simulate();

        List<LoadInfoResponse> expectedLoads = List.of(new LoadInfoResponse("p1", "Passenger"),
                new LoadInfoResponse("f1", "Freight"));
        assertListAreEqualIgnoringOrder(expectedLoads, controller.getTrainInfo("train1").getLoads());
        assertEquals(List.of(), controller.getStationInfo("s1").getLoads());
    }

    @Test
    public void testCommuterTrainTakesAtMostFiftyPassengers() {
        TrainsController controller = createControllerWithTrack("PassengerStation", 10.0);
        for (int i = 1; i <= COMMUTER_TRAIN_MAX_PASSENGERS + 1; i++) {
            controller.createPassenger("s1", "s2", String.format("p%02d", i));
        }
        createTrain(controller, "train1", "CommuterTrain", "s1", List.of("s1", "s2"));

        controller.simulate();

        // Loads board in ID order, so the last ID is the one left behind.
        assertEquals(COMMUTER_TRAIN_MAX_PASSENGERS, controller.getTrainInfo("train1").getLoads().size());
        assertEquals(List.of(new LoadInfoResponse("p51", "Passenger")), controller.getStationInfo("s1").getLoads());
    }

    // Task B: loading priority

    @Test
    public void testTrainsLoadInIdOrder() {
        TrainsController controller = createControllerWithTrack("PassengerStation", 10.0);
        controller.createPassenger("s1", "s2", "passenger1");
        controller.createPassenger("s1", "s2", "passenger2");
        createTrain(controller, "abc", "CommuterTrain", "s1", List.of("s1", "s2"));
        createTrain(controller, "ABC", "CommuterTrain", "s1", List.of("s1", "s2"));

        controller.simulate();

        // Uppercase sorts before lowercase, so "ABC" loads first and has room for both.
        List<LoadInfoResponse> expectedLoads = List.of(new LoadInfoResponse("passenger1", "Passenger"),
                new LoadInfoResponse("passenger2", "Passenger"));
        assertListAreEqualIgnoringOrder(expectedLoads, controller.getTrainInfo("ABC").getLoads());
        assertEquals(List.of(), controller.getTrainInfo("abc").getLoads());
    }

    @Test
    public void testEachTrainTakesNextLoadInIdOrder() {
        TrainsController controller = createControllerWithTrack("FreightStation", 10.0);
        controller.createFreight("s1", "s2", "freight2", 4000);
        controller.createFreight("s1", "s2", "freight1", 4000);
        createTrain(controller, "abc", "FreightTrain", "s1", List.of("s1", "s2"));
        createTrain(controller, "ABC", "FreightTrain", "s1", List.of("s1", "s2"));

        controller.simulate();

        // Each train only has room for one of the two loads.
        assertEquals(List.of(new LoadInfoResponse("freight1", "Freight")), controller.getTrainInfo("ABC").getLoads());
        assertEquals(List.of(new LoadInfoResponse("freight2", "Freight")), controller.getTrainInfo("abc").getLoads());
    }

    @Test
    public void testLoadsAreNotOptimised() {
        TrainsController controller = createControllerWithTrack("FreightStation", 10.0);
        controller.createFreight("s1", "s2", "a", 4000);
        controller.createFreight("s1", "s2", "b", 4000);
        controller.createFreight("s1", "s2", "c", 2000);
        createTrain(controller, "train1", "FreightTrain", "s1", List.of("s1", "s2"));

        controller.simulate();

        // "b" doesn't fit after "a", but "c" still does.
        List<LoadInfoResponse> expectedLoads = List.of(new LoadInfoResponse("a", "Freight"),
                new LoadInfoResponse("c", "Freight"));
        assertListAreEqualIgnoringOrder(expectedLoads, controller.getTrainInfo("train1").getLoads());
        assertEquals(List.of(new LoadInfoResponse("b", "Freight")), controller.getStationInfo("s1").getLoads());
    }

    // Task B: freight slowdown

    @Test
    public void testFreightSlowsTrainBySpecExample() {
        TrainsController controller = createControllerWithTrack("FreightStation", 100.0);
        controller.createFreight("s1", "s2", "f1", 500);
        controller.createFreight("s1", "s2", "f2", 200);
        createTrain(controller, "train1", "FreightTrain", "s1", List.of("s1", "s2"));

        // 700 kg of freight is 7% slower: 4 km/min becomes 3.72 km/min.
        controller.simulate();
        assertEquals(new Position(3.72, 0.0), controller.getTrainInfo("train1").getPosition());

        controller.simulate(9);
        assertEquals(new Position(37.2, 0.0), controller.getTrainInfo("train1").getPosition());
    }

    @Test
    public void testFreightSlowsMaglevTrain() {
        TrainsController controller = createControllerWithTrack("CentralStation", 100.0);
        controller.createFreight("s1", "s2", "f1", 1000);
        createTrain(controller, "train1", "MaglevTrain", "s1", List.of("s1", "s2"));

        // 1000 kg of freight is 10% slower: 6 km/min becomes 5.4 km/min.
        controller.simulate();

        assertEquals(new Position(5.4, 0.0), controller.getTrainInfo("train1").getPosition());
    }

    @Test
    public void testPassengersDoNotSlowCommuterTrain() {
        TrainsController controller = createControllerWithTrack("PassengerStation", 20.0);
        controller.createPassenger("s1", "s2", "p1");
        controller.createPassenger("s1", "s2", "p2");
        createTrain(controller, "train1", "CommuterTrain", "s1", List.of("s1", "s2"));

        controller.simulate();

        assertEquals(new Position(2.0, 0.0), controller.getTrainInfo("train1").getPosition());
    }

    @Test
    public void testTrainSpeedReturnsAfterUnloading() {
        TrainsController controller = createControllerWithTrack("FreightStation", 3.0);
        controller.createStation("s3", "FreightStation", 103.0, 0.0);
        controller.createTrack("t2-3", "s2", "s3");
        controller.createFreight("s1", "s2", "f1", 1000);
        createTrain(controller, "train1", "FreightTrain", "s1", List.of("s1", "s2", "s3"));

        // The train reaches s2 on the first tick and unloads there.
        controller.simulate();
        assertEquals("s2", controller.getTrainInfo("train1").getLocation());

        // Empty again, so it leaves s2 at the full 4 km/min.
        controller.simulate();
        assertEquals(new Position(7.0, 0.0), controller.getTrainInfo("train1").getPosition());
    }

    // Task B: refrigerated freight

    @Test
    public void testRefrigeratedFreightSpoilsAtStation() {
        TrainsController controller = createControllerWithTrack("FreightStation", 10.0);
        controller.createRefrigeratedFreight("s1", "s2", "r1", 100, 3);

        controller.simulate(2);
        assertEquals(List.of(new LoadInfoResponse("r1", "RefrigeratedFreight")),
                controller.getStationInfo("s1").getLoads());

        controller.simulate();
        assertEquals(List.of(), controller.getStationInfo("s1").getLoads());
    }

    @Test
    public void testRefrigeratedFreightEmbarksAtThreshold() {
        // 40 km at 4 km/min takes 10 minutes, and the freight has exactly 10.
        TrainsController controller = createControllerWithTrack("FreightStation", 40.0);
        controller.createRefrigeratedFreight("s1", "s2", "r1", 100, 10);
        createTrain(controller, "train1", "FreightTrain", "s1", List.of("s1", "s2"));

        controller.simulate();

        assertEquals(List.of(new LoadInfoResponse("r1", "RefrigeratedFreight")),
                controller.getTrainInfo("train1").getLoads());
    }

    @Test
    public void testRefrigeratedFreightDoesNotEmbarkPastThreshold() {
        // 44 km at 4 km/min takes 11 minutes, and the freight only has 10.
        TrainsController controller = createControllerWithTrack("FreightStation", 44.0);
        controller.createRefrigeratedFreight("s1", "s2", "r1", 100, 10);
        createTrain(controller, "train1", "FreightTrain", "s1", List.of("s1", "s2"));

        controller.simulate();

        assertEquals(List.of(), controller.getTrainInfo("train1").getLoads());
        assertEquals(List.of(new LoadInfoResponse("r1", "RefrigeratedFreight")),
                controller.getStationInfo("s1").getLoads());
    }

    @Test
    public void testSpoiledFreightIsRemovedFromTrain() {
        // The embark check ignores the freight's own weight, so it boards with 10
        // minutes for a 10 minute trip. Its 1000 kg then slows the train to 3.6 km/min.
        TrainsController controller = createControllerWithTrack("FreightStation", 40.0);
        controller.createRefrigeratedFreight("s1", "s2", "r1", 1000, 10);
        createTrain(controller, "train1", "FreightTrain", "s1", List.of("s1", "s2"));

        controller.simulate(10);
        assertEquals(new Position(36.0, 0.0), controller.getTrainInfo("train1").getPosition());
        assertEquals(List.of(), controller.getTrainInfo("train1").getLoads());

        // Without the spoiled freight the train covers the last 4 km in one tick.
        controller.simulate();
        assertEquals("s2", controller.getTrainInfo("train1").getLocation());
    }

    // Task B: more load scenarios

    @Test
    public void testFreightIsRemovedOnArrival() {
        TrainsController controller = createControllerWithTrack("FreightStation", 10.0);
        controller.createFreight("s1", "s2", "f1", 500);
        createTrain(controller, "train1", "FreightTrain", "s1", List.of("s1", "s2"));

        // 500 kg of freight slows the train to 3.8 km/min, so 10 km takes three ticks.
        controller.simulate(3);

        assertEquals("s2", controller.getTrainInfo("train1").getLocation());
        assertEquals(List.of(), controller.getTrainInfo("train1").getLoads());
        assertEquals(List.of(), controller.getStationInfo("s2").getLoads());
    }

    @Test
    public void testTrainsLoadInOrderOfDigitsUppercaseLowercase() {
        TrainsController controller = createControllerWithTrack("FreightStation", 10.0);
        controller.createFreight("s1", "s2", "f1", 4000);
        controller.createFreight("s1", "s2", "f2", 4000);
        controller.createFreight("s1", "s2", "f3", 4000);
        createTrain(controller, "a", "FreightTrain", "s1", List.of("s1", "s2"));
        createTrain(controller, "A", "FreightTrain", "s1", List.of("s1", "s2"));
        createTrain(controller, "1", "FreightTrain", "s1", List.of("s1", "s2"));

        controller.simulate();

        // Each train has room for one load, so the order the trains load in decides who gets which.
        assertEquals(List.of(new LoadInfoResponse("f1", "Freight")), controller.getTrainInfo("1").getLoads());
        assertEquals(List.of(new LoadInfoResponse("f2", "Freight")), controller.getTrainInfo("A").getLoads());
        assertEquals(List.of(new LoadInfoResponse("f3", "Freight")), controller.getTrainInfo("a").getLoads());
    }

    @Test
    public void testPassengerTravelsAcrossWrapOfCyclicalRoute() {
        TrainsController controller = createControllerWithSquareLoop(6.0);
        controller.createPassenger("s3", "s2", "p1");
        createTrain(controller, "train1", "MaglevTrain", "s3", List.of("s1", "s2", "s3", "s4"));

        // From s3 the train only reaches s2 by going on to s4 and wrapping round to s1.
        controller.simulate();
        assertEquals(List.of(new LoadInfoResponse("p1", "Passenger")), controller.getTrainInfo("train1").getLoads());

        controller.simulate(2);
        assertEquals("s2", controller.getTrainInfo("train1").getLocation());
        assertEquals(List.of(), controller.getTrainInfo("train1").getLoads());
    }

    // Task B: more refrigerated freight scenarios

    @Test
    public void testRefrigeratedFreightLosesTimeWhileWaitingAtStation() {
        TrainsController controller = createControllerWithTrack("FreightStation", 4.0);
        controller.createStation("s3", "FreightStation", 44.0, 0.0);
        controller.createTrack("t2-3", "s2", "s3");
        controller.createRefrigeratedFreight("s2", "s3", "r1", 100, 10);
        createTrain(controller, "train1", "FreightTrain", "s1", List.of("s1", "s2", "s3"));

        // The train reaches s2 on the first tick. By the time it leaves, the freight has
        // 9 minutes left for a 10 minute trip, so it is left behind.
        controller.simulate(2);

        assertEquals(List.of(), controller.getTrainInfo("train1").getLoads());
        assertEquals(List.of(new LoadInfoResponse("r1", "RefrigeratedFreight")),
                controller.getStationInfo("s2").getLoads());
    }

    @Test
    public void testRefrigeratedTravelTimeUsesFreightAlreadyOnTrain() {
        TrainsController controller = createControllerWithTrack("FreightStation", 3.0);
        controller.createStation("s3", "FreightStation", 43.0, 0.0);
        controller.createTrack("t2-3", "s2", "s3");
        controller.createFreight("s1", "s3", "f1", 1000);
        controller.createRefrigeratedFreight("s2", "s3", "r1", 100, 12);
        createTrain(controller, "train1", "FreightTrain", "s1", List.of("s1", "s2", "s3"));

        // The train reaches s2 on the first tick carrying 1000 kg, which slows it to 3.6 km/min.
        // The freight then has 11 minutes: enough for 40 km at 4 km/min, but not at 3.6 km/min.
        controller.simulate(2);

        assertEquals(List.of(new LoadInfoResponse("f1", "Freight")), controller.getTrainInfo("train1").getLoads());
        assertEquals(List.of(new LoadInfoResponse("r1", "RefrigeratedFreight")),
                controller.getStationInfo("s2").getLoads());
    }

    @Test
    public void testRefrigeratedFreightEmbarksAcrossWrapOfCyclicalRoute() {
        // s4 back to s1 is 60 km, which takes a maglev exactly 10 minutes.
        TrainsController controller = createControllerWithSquareLoop(60.0);
        controller.createRefrigeratedFreight("s4", "s1", "r1", 100, 10);
        createTrain(controller, "train1", "MaglevTrain", "s4", List.of("s1", "s2", "s3", "s4"));

        controller.simulate();

        assertEquals(List.of(new LoadInfoResponse("r1", "RefrigeratedFreight")),
                controller.getTrainInfo("train1").getLoads());
    }

    // Task C: breakable tracks

    @Test
    public void testCreateBreakableTrackIsUnbroken() {
        TrainsController controller = createControllerWithBreakableTrack("PassengerStation", 2.0);

        assertEquals(new TrackInfoResponse("t1-2", "s1", "s2", TrackType.UNBROKEN, 10),
                controller.getTrackInfo("t1-2"));
    }

    @Test
    public void testCreateUnbreakableTrackIsNormal() {
        TrainsController controller = createControllerWithTwoStations();

        controller.createTrack("t1-2", "s1", "s2", false);

        assertEquals(new TrackInfoResponse("t1-2", "s1", "s2", TrackType.NORMAL, NORMAL_TRACK_DURABILITY),
                controller.getTrackInfo("t1-2"));
    }

    @Test
    public void testEmptyTrainDamagesTrackByOne() {
        TrainsController controller = createControllerWithBreakableTrack("PassengerStation", 2.0);
        createTrain(controller, "train1", "CommuterTrain", "s1", List.of("s1", "s2"));

        controller.simulate();

        assertEquals(new TrackInfoResponse("t1-2", "s1", "s2", TrackType.UNBROKEN, 9),
                controller.getTrackInfo("t1-2"));
    }

    @Test
    public void testLoadedTrainDamagesTrackBySpecExample() {
        TrainsController controller = createControllerWithBreakableTrack("FreightStation", 2.0);
        controller.createFreight("s1", "s2", "f1", 2500);
        createTrain(controller, "train1", "FreightTrain", "s1", List.of("s1", "s2"));

        // 2500 kg is 1 + ceil(2.5) = 4 damage, counted before the freight is unloaded.
        controller.simulate();

        assertEquals(6, controller.getTrackInfo("t1-2").getDurability());
    }

    @Test
    public void testExactlyOneTonneDamagesTrackByTwo() {
        TrainsController controller = createControllerWithBreakableTrack("FreightStation", 2.0);
        controller.createFreight("s1", "s2", "f1", 1000);
        createTrain(controller, "train1", "FreightTrain", "s1", List.of("s1", "s2"));

        controller.simulate();

        assertEquals(8, controller.getTrackInfo("t1-2").getDurability());
    }

    @Test
    public void testPassengerWeightCountsTowardsTrackDamage() {
        TrainsController controller = createControllerWithBreakableTrack("PassengerStation", 2.0);
        controller.createPassenger("s1", "s2", "p1");
        createTrain(controller, "train1", "CommuterTrain", "s1", List.of("s1", "s2"));

        // 70 kg rounds up to one tonne: 1 + 1 = 2 damage.
        controller.simulate();

        assertEquals(8, controller.getTrackInfo("t1-2").getDurability());
    }

    @Test
    public void testTrackIsOnlyDamagedWhenTrainArrives() {
        TrainsController controller = createControllerWithBreakableTrack("PassengerStation", 20.0);
        createTrain(controller, "train1", "CommuterTrain", "s1", List.of("s1", "s2"));

        controller.simulate();

        assertEquals(10, controller.getTrackInfo("t1-2").getDurability());
    }

    @Test
    public void testNormalTrackIsNotDamaged() {
        TrainsController controller = createControllerWithTrack("PassengerStation", 2.0);
        createTrain(controller, "train1", "CommuterTrain", "s1", List.of("s1", "s2"));

        controller.simulate();

        assertEquals(new TrackInfoResponse("t1-2", "s1", "s2", TrackType.NORMAL, NORMAL_TRACK_DURABILITY),
                controller.getTrackInfo("t1-2"));
    }

    @Test
    public void testDamagedTrackDoesNotRepairUntilBroken() {
        TrainsController controller = createControllerWithBreakableTrack("PassengerStation", 2.0);
        controller.createStation("s3", "PassengerStation", 42.0, 0.0);
        controller.createTrack("t2-3", "s2", "s3");
        createTrain(controller, "train1", "CommuterTrain", "s1", List.of("s1", "s2", "s3"));

        // The train crosses t1-2 on the first tick, then spends the rest on t2-3.
        controller.simulate(5);

        assertEquals(new TrackInfoResponse("t1-2", "s1", "s2", TrackType.UNBROKEN, 9),
                controller.getTrackInfo("t1-2"));
    }

    @Test
    public void testTrackBreaksAtZeroDurability() {
        TrainsController controller = createControllerWithBreakableTrack("PassengerStation", 2.0);
        createTrain(controller, "train1", "CommuterTrain", "s1", List.of("s1", "s2"));

        // An empty train crossing every tick does 1 damage each time.
        controller.simulate(9);
        assertEquals(new TrackInfoResponse("t1-2", "s1", "s2", TrackType.UNBROKEN, 1),
                controller.getTrackInfo("t1-2"));

        controller.simulate();
        assertEquals(new TrackInfoResponse("t1-2", "s1", "s2", TrackType.BROKEN, 0),
                controller.getTrackInfo("t1-2"));
    }

    @Test
    public void testTrackDurabilityNeverGoesBelowZero() {
        TrainsController controller = createControllerWithTrackAboutToBreak(2.0);
        controller.createFreight("s1", "s2", "f3", 4000);
        createTrain(controller, "c", "FreightTrain", "s1", List.of("s1", "s2"));

        // Three trains each do 5 damage to a track with 10 durability.
        controller.simulate();

        assertEquals(new TrackInfoResponse("t1-2", "s1", "s2", TrackType.BROKEN, 0),
                controller.getTrackInfo("t1-2"));
    }

    @Test
    public void testTrackStaysUsableUntilEndOfTick() {
        TrainsController controller = createControllerWithTrackAboutToBreak(2.0);
        createTrain(controller, "c", "CommuterTrain", "s1", List.of("s1", "s2"));

        // "a" and "b" take the durability to 0, but the track only breaks after every train has moved.
        controller.simulate();

        assertEquals("s2", controller.getTrainInfo("c").getLocation());
    }

    @Test
    public void testBrokenTrackRepairsOnePerTick() {
        TrainsController controller = createControllerWithTrackAboutToBreak(2.0);

        controller.simulate();
        assertEquals(0, controller.getTrackInfo("t1-2").getDurability());

        controller.simulate();
        assertEquals(new TrackInfoResponse("t1-2", "s1", "s2", TrackType.BROKEN, 1),
                controller.getTrackInfo("t1-2"));

        controller.simulate(8);
        assertEquals(new TrackInfoResponse("t1-2", "s1", "s2", TrackType.BROKEN, 9),
                controller.getTrackInfo("t1-2"));
    }

    @Test
    public void testTrackBecomesUnbrokenAtFullDurability() {
        TrainsController controller = createControllerWithTrackAboutToBreak(2.0);

        // Broken at the end of tick 1, then one durability per tick for ten ticks.
        controller.simulate(11);

        assertEquals(new TrackInfoResponse("t1-2", "s1", "s2", TrackType.UNBROKEN, 10),
                controller.getTrackInfo("t1-2"));
    }

    @Test
    public void testTrainWaitsAtStationForBrokenTrack() {
        TrainsController controller = createControllerWithTrackAboutToBreak(2.0);

        // "a" reaches s2 on tick 1 and the track breaks behind it, so it cannot go back on tick 2.
        controller.simulate(2);
        assertEquals("s2", controller.getTrainInfo("a").getLocation());

        controller.simulate(9);
        assertEquals("s2", controller.getTrainInfo("a").getLocation());

        // The track is whole again at the end of tick 11, so the train leaves on tick 12.
        controller.simulate();
        assertEquals("s1", controller.getTrainInfo("a").getLocation());
    }

    @Test
    public void testTrainOnBrokenTrackStops() {
        TrainsController controller = createControllerWithTrackAboutToBreak(4.5);
        createTrain(controller, "c", "CommuterTrain", "s1", List.of("s1", "s2"));

        // "a" and "b" arrive on tick 2 and break the track while "c" is still 0.5 km short.
        controller.simulate(2);
        assertEquals(new Position(4.0, 0.0), controller.getTrainInfo("c").getPosition());

        controller.simulate(10);
        assertEquals(new Position(4.0, 0.0), controller.getTrainInfo("c").getPosition());
        assertEquals("t1-2", controller.getTrainInfo("c").getLocation());

        controller.simulate();
        assertEquals("s2", controller.getTrainInfo("c").getLocation());
    }

    // Task C: repair trains and technicians

    @Test
    public void testCreateTechnician() {
        TrainsController controller = createControllerWithTrack("PassengerStation", 10.0);

        controller.createPassenger("s1", "s2", "tech1", true);

        assertEquals(List.of(new LoadInfoResponse("tech1", "Technician")), controller.getStationInfo("s1").getLoads());
    }

    @Test
    public void testCreatePassengerWhoIsNotTechnician() {
        TrainsController controller = createControllerWithTrack("PassengerStation", 10.0);

        controller.createPassenger("s1", "s2", "p1", false);

        assertEquals(List.of(new LoadInfoResponse("p1", "Passenger")), controller.getStationInfo("s1").getLoads());
    }

    @Test
    public void testCreateRepairTrain() {
        TrainsController controller = createControllerWithTrack("PassengerStation", 10.0);

        createTrain(controller, "train1", "RepairTrain", "s1", List.of("s1", "s2"));

        assertEquals(new TrainInfoResponse("train1", "s1", "RepairTrain", new Position(0.0, 0.0)),
                controller.getTrainInfo("train1"));
    }

    @Test
    public void testRepairTrainMovesAtCommuterSpeed() {
        TrainsController controller = createControllerWithTrack("PassengerStation", 20.0);
        createTrain(controller, "train1", "RepairTrain", "s1", List.of("s1", "s2"));

        controller.simulate();

        assertEquals(new Position(2.0, 0.0), controller.getTrainInfo("train1").getPosition());
    }

    @Test
    public void testRepairTrainTakesPassengersAndTechnicians() {
        TrainsController controller = createControllerWithTrack("PassengerStation", 10.0);
        controller.createPassenger("s1", "s2", "p1");
        controller.createPassenger("s1", "s2", "tech1", true);
        createTrain(controller, "train1", "RepairTrain", "s1", List.of("s1", "s2"));

        controller.simulate();

        List<LoadInfoResponse> expectedLoads = List.of(new LoadInfoResponse("p1", "Passenger"),
                new LoadInfoResponse("tech1", "Technician"));
        assertListAreEqualIgnoringOrder(expectedLoads, controller.getTrainInfo("train1").getLoads());
    }

    @Test
    public void testCommuterTrainTakesTechnician() {
        TrainsController controller = createControllerWithTrack("PassengerStation", 10.0);
        controller.createPassenger("s1", "s2", "tech1", true);
        createTrain(controller, "train1", "CommuterTrain", "s1", List.of("s1", "s2"));

        controller.simulate();

        assertEquals(List.of(new LoadInfoResponse("tech1", "Technician")),
                controller.getTrainInfo("train1").getLoads());
    }

    @Test
    public void testRepairTrainDoesNotDamageTrack() {
        TrainsController controller = createControllerWithBreakableTrack("PassengerStation", 2.0);
        createTrain(controller, "train1", "RepairTrain", "s1", List.of("s1", "s2"));

        controller.simulate();

        assertEquals("s2", controller.getTrainInfo("train1").getLocation());
        assertEquals(new TrackInfoResponse("t1-2", "s1", "s2", TrackType.UNBROKEN, 10),
                controller.getTrackInfo("t1-2"));
    }

    @Test
    public void testRepairTrainMovesOnBrokenTrack() {
        TrainsController controller = createControllerWithTrackAboutToBreak(2.0);
        createTrain(controller, "r", "RepairTrain", "s1", List.of("s1", "s2"));

        // Everything reaches s2 on tick 1 and the track breaks. Only the repair train can go back.
        controller.simulate(2);

        assertEquals("s1", controller.getTrainInfo("r").getLocation());
        assertEquals("s2", controller.getTrainInfo("a").getLocation());
    }

    @Test
    public void testRepairTrainWithoutTechniciansGivesNoBonus() {
        TrainsController controller = createControllerWithTrackAboutToBreak(2.0);
        createTrain(controller, "r", "RepairTrain", "s1", List.of("s1", "s2"));

        // The repair train crosses the broken track on tick 2, but only the default repair applies.
        controller.simulate(2);

        assertEquals(new TrackInfoResponse("t1-2", "s1", "s2", TrackType.BROKEN, 1),
                controller.getTrackInfo("t1-2"));
    }

    @Test
    public void testTwoTechniciansOnRepairTrainRepairFivePerTick() {
        // s0 - s1 is a normal track. s1 - s2 is breakable and 2.2 km long, so the two
        // heavy freight trains break it on tick 1 and the repair train needs two ticks to cross.
        TrainsController controller = new TrainsController();
        controller.createStation("s0", "CentralStation", 0.0, 0.0);
        controller.createStation("s1", "CentralStation", 2.0, 0.0);
        controller.createStation("s2", "CentralStation", 4.2, 0.0);
        controller.createTrack("t0-1", "s0", "s1");
        controller.createTrack("t1-2", "s1", "s2", true);
        controller.createFreight("s1", "s2", "f1", 4000);
        controller.createFreight("s1", "s2", "f2", 4000);
        controller.createPassenger("s0", "s2", "tech1", true);
        controller.createPassenger("s0", "s2", "tech2", true);
        createTrain(controller, "a", "FreightTrain", "s1", List.of("s1", "s2"));
        createTrain(controller, "b", "FreightTrain", "s1", List.of("s1", "s2"));
        createTrain(controller, "r", "RepairTrain", "s0", List.of("s0", "s1", "s2"));

        controller.simulate();
        assertEquals(new TrackInfoResponse("t1-2", "s1", "s2", TrackType.BROKEN, 0),
                controller.getTrackInfo("t1-2"));

        // The spec's example: 1 by default plus 2 for each of the two technicians.
        controller.simulate();
        assertEquals(new TrackInfoResponse("t1-2", "s1", "s2", TrackType.BROKEN, 5),
                controller.getTrackInfo("t1-2"));
    }

    @Test
    public void testTechniciansOnOtherTrainGiveNoBonus() {
        TrainsController controller = createControllerWithTrackAboutToBreak(4.5);
        controller.createPassenger("s1", "s2", "tech1", true);
        controller.createPassenger("s1", "s2", "tech2", true);
        createTrain(controller, "c", "CommuterTrain", "s1", List.of("s1", "s2"));

        // The commuter train is stuck on the broken track with both technicians on board.
        controller.simulate(3);

        assertEquals(new TrackInfoResponse("t1-2", "s1", "s2", TrackType.BROKEN, 1),
                controller.getTrackInfo("t1-2"));
    }

    // Helpers

    private static void createTrain(TrainsController controller, String trainId, String type, String stationId,
            List<String> route) {
        assertDoesNotThrow(() -> {
            controller.createTrain(trainId, type, stationId, route);
        });
    }

    /**
     * Two stations of the given type on the x-axis, s1 at the origin and s2
     * the given distance away, joined by breakable track t1-2.
     */
    private static TrainsController createControllerWithBreakableTrack(String stationType, double distance) {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", stationType, 0.0, 0.0);
        controller.createStation("s2", stationType, distance, 0.0);
        controller.createTrack("t1-2", "s1", "s2", true);
        return controller;
    }

    /**
     * Two central stations joined by breakable track t1-2, with freight
     * trains "a" and "b" at s1 that each take 4000 kg to s2. Each does 5
     * damage when it arrives, so the track breaks on the tick they arrive.
     * They travel at 2.4 km/min.
     */
    private static TrainsController createControllerWithTrackAboutToBreak(double distance) {
        TrainsController controller = createControllerWithBreakableTrack("CentralStation", distance);
        controller.createFreight("s1", "s2", "f1", 4000);
        controller.createFreight("s1", "s2", "f2", 4000);
        createTrain(controller, "a", "FreightTrain", "s1", List.of("s1", "s2"));
        createTrain(controller, "b", "FreightTrain", "s1", List.of("s1", "s2"));
        return controller;
    }

    /**
     * Four central stations on the corners of a square with the given side
     * length, joined in a loop s1 - s2 - s3 - s4 - s1.
     */
    private static TrainsController createControllerWithSquareLoop(double side) {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "CentralStation", 0.0, 0.0);
        controller.createStation("s2", "CentralStation", side, 0.0);
        controller.createStation("s3", "CentralStation", side, side);
        controller.createStation("s4", "CentralStation", 0.0, side);
        controller.createTrack("t1-2", "s1", "s2");
        controller.createTrack("t2-3", "s2", "s3");
        controller.createTrack("t3-4", "s3", "s4");
        controller.createTrack("t4-1", "s4", "s1");
        return controller;
    }

    /**
     * Two stations of the given type on the x-axis, s1 at the origin and s2
     * the given distance away, joined by track t1-2.
     */
    private static TrainsController createControllerWithTrack(String stationType, double distance) {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", stationType, 0.0, 0.0);
        controller.createStation("s2", stationType, distance, 0.0);
        controller.createTrack("t1-2", "s1", "s2");
        return controller;
    }

    /**
     * Three passenger stations in a line, each 2 km (one commuter tick) apart.
     */
    private static TrainsController createControllerWithThreeStationLine() {
        TrainsController controller = createControllerWithTrack("PassengerStation", 2.0);
        controller.createStation("s3", "PassengerStation", 4.0, 0.0);
        controller.createTrack("t2-3", "s2", "s3");
        return controller;
    }

    /**
     * A central station s1 and a freight station s2 one commuter tick apart,
     * with s2 filled to its limit by trains "b", "c" and "d".
     */
    private static TrainsController createControllerWithFullFreightStation() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "CentralStation", 0.0, 0.0);
        controller.createStation("s2", "FreightStation", 2.0, 0.0);
        controller.createTrack("t1-2", "s1", "s2");
        for (String trainId : List.of("b", "c", "d")) {
            createTrain(controller, trainId, "CommuterTrain", "s2", List.of("s1", "s2"));
        }
        return controller;
    }

    /**
     * Two central stations 10 km apart, with passenger p1 and freight f1
     * waiting at s1 for s2.
     */
    private static TrainsController createControllerWithPassengerAndFreight() {
        TrainsController controller = createControllerWithTrack("CentralStation", 10.0);
        controller.createPassenger("s1", "s2", "p1");
        controller.createFreight("s1", "s2", "f1", 500);
        return controller;
    }

    /**
     * Three central stations with a track between every pair.
     */
    private static TrainsController createControllerWithTriangleNetwork() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "CentralStation", 0.0, 0.0);
        controller.createStation("s2", "CentralStation", 10.0, 0.0);
        controller.createStation("s3", "CentralStation", 10.0, 10.0);
        controller.createTrack("t1-2", "s1", "s2");
        controller.createTrack("t2-3", "s2", "s3");
        controller.createTrack("t3-1", "s3", "s1");
        return controller;
    }

    private static TrainsController createControllerWithTwoStations() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "SupplyStation", 1.0, 1.0);
        controller.createStation("s2", "FreightStation", 10.0, 10.0);
        return controller;
    }

    /**
     * Four stations of different types on the corners of a square, joined
     * s1 - s2 - s3 - s4 with no track between s4 and s1.
     */
    private static TrainsController createControllerWithLinearNetwork() {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", "PassengerStation", 0.0, 0.0);
        controller.createStation("s2", "CentralStation", 10.0, 0.0);
        controller.createStation("s3", "FreightStation", 10.0, 10.0);
        controller.createStation("s4", "SupplyStation", 0.0, 10.0);
        controller.createTrack("t1-2", "s1", "s2");
        controller.createTrack("t2-3", "s2", "s3");
        controller.createTrack("t3-4", "s3", "s4");
        return controller;
    }

    /**
     * The linear network with the loop closed by a track between s4 and s1.
     */
    private static TrainsController createControllerWithCyclicalNetwork() {
        TrainsController controller = createControllerWithLinearNetwork();
        controller.createTrack("t4-1", "s4", "s1");
        return controller;
    }

    /**
     * Creates trainCount trains at a station of the given type and checks that
     * every one of them is docked there.
     */
    private static void assertStationDocksTrains(String stationType, int trainCount) {
        TrainsController controller = new TrainsController();
        controller.createStation("s1", stationType, 1.0, 1.0);
        controller.createStation("s2", "SupplyStation", 10.0, 10.0);
        controller.createTrack("t1-2", "s1", "s2");

        List<TrainInfoResponse> expectedTrains = new ArrayList<>();
        for (int i = 1; i <= trainCount; i++) {
            String trainId = "train" + i;
            assertDoesNotThrow(() -> {
                controller.createTrain(trainId, "CommuterTrain", "s1", List.of("s1", "s2"));
            });
            expectedTrains.add(new TrainInfoResponse(trainId, "s1", "CommuterTrain", new Position(1.0, 1.0)));
        }

        assertListAreEqualIgnoringOrder(expectedTrains, controller.getStationInfo("s1").getTrains());
    }
}
