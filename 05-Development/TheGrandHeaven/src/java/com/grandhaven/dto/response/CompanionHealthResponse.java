package com.grandhaven.dto.response;

import java.util.ArrayList;
import java.util.List;

/**
 * Dữ liệu màn "Hồ sơ sức khỏe của khách đi cùng": chọn gói → chọn khách → nhập; và danh sách gói đã kết thúc còn
 * hồ sơ để xoá.
 *
 * <p>Layer: DTO Response
 * <p>Module: 1
 * <p>UC: UC02, UC05
 * <p>BR: BR-03, BR-04
 *
 * @author TheGrandHaven Team
 */
public class CompanionHealthResponse {

    /** Một người ở trong phòng. {@code editable} = khách chỉ có tên trong bản khai, người đặt nhập hộ được. */
    public static final class Person {
        private final int declarationId;
        private final String name;
        private final boolean editable;
        private final boolean self;
        private final int savedCount;

        public Person(int declarationId, String name, boolean editable, boolean self, int savedCount) {
            this.declarationId = declarationId;
            this.name = name;
            this.editable = editable;
            this.self = self;
            this.savedCount = savedCount;
        }

        public int getDeclarationId() { return declarationId; }
        public String getName() { return name; }
        public boolean isEditable() { return editable; }
        public boolean isSelf() { return self; }
        public boolean isAccount() { return !editable; }
        public int getSavedCount() { return savedCount; }
        public boolean isHasData() { return savedCount > 0; }
    }

    /** Một phòng (villa) của gói và những người ở trong đó. */
    public static final class Room {
        private final int roomBookingId;
        private final String villaNumber;
        private final List<Person> people;

        public Room(int roomBookingId, String villaNumber, List<Person> people) {
            this.roomBookingId = roomBookingId;
            this.villaNumber = villaNumber;
            this.people = List.copyOf(people);
        }

        public int getRoomBookingId() { return roomBookingId; }
        public String getVillaNumber() { return villaNumber; }
        public List<Person> getPeople() { return people; }
    }

    /** Gói đã kết thúc còn hồ sơ nhập hộ — có thể xoá (UC05). */
    public static final class DeletableStay {
        private final MyBookingCardDto stay;
        private final int rows;
        private final int guests;

        public DeletableStay(MyBookingCardDto stay, int rows, int guests) {
            this.stay = stay;
            this.rows = rows;
            this.guests = guests;
        }

        public MyBookingCardDto getStay() { return stay; }
        public int getRows() { return rows; }
        public int getGuests() { return guests; }
    }

    private List<MyBookingCardDto> stays = new ArrayList<>();
    private MyBookingCardDto stay;
    private List<Room> rooms = new ArrayList<>();
    private boolean booker = true;
    private Person selected;
    private List<HealthProfileResponse> records = new ArrayList<>();
    private List<DeletableStay> deletable = new ArrayList<>();

    public List<MyBookingCardDto> getStays() { return stays; }
    public void setStays(List<MyBookingCardDto> stays) { this.stays = stays; }

    public MyBookingCardDto getStay() { return stay; }
    public void setStay(MyBookingCardDto stay) { this.stay = stay; }

    public List<Room> getRooms() { return rooms; }
    public void setRooms(List<Room> rooms) { this.rooms = rooms; }

    public boolean isBooker() { return booker; }
    public void setBooker(boolean booker) { this.booker = booker; }

    public Person getSelected() { return selected; }
    public void setSelected(Person selected) { this.selected = selected; }

    public List<HealthProfileResponse> getRecords() { return records; }
    public void setRecords(List<HealthProfileResponse> records) { this.records = records; }

    public List<DeletableStay> getDeletable() { return deletable; }
    public void setDeletable(List<DeletableStay> deletable) { this.deletable = deletable; }
}
