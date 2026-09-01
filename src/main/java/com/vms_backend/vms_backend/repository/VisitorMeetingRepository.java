package com.vms_backend.vms_backend.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.vms_backend.vms_backend.entity.VisitorMeeting;

public interface VisitorMeetingRepository
        extends JpaRepository<VisitorMeeting, Integer> {

    List<VisitorMeeting> findByMobileNo(String mobileNo);

    Optional<VisitorMeeting>
    findFirstByMobileNoOrderByMeetingIdDesc(
            String mobileNo
    );

    List<VisitorMeeting> findByHostId(String hostId);

    List<VisitorMeeting> findByHostIdOrderByMeetingIdDesc(String hostId);

    List<VisitorMeeting> findAllByOrderByMeetingIdDesc();

    Optional<VisitorMeeting>
    findFirstByHostIdAndMobileNoOrderByMeetingIdDesc(
            String hostId,
            String mobileNo
    );

    Optional<VisitorMeeting>
    findFirstByHostIdOrderByMeetingIdDesc(
            String hostId
    );

    @Query("""
            SELECT vm
            FROM VisitorMeeting vm
            WHERE vm.mobileNo = :mobileNo
              AND vm.acceptFlag = 'Y'
              AND vm.approvedMeetingDate = :today
            ORDER BY vm.approvedMeetingTime DESC
            """)
    List<VisitorMeeting> findAcceptedMeetingsForToday(
            @Param("mobileNo") String mobileNo,
            @Param("today") LocalDate today
    );

    /*
     * Get maximum 3-digit pass sequence for the given date.
     *
     * Valid:
     * PASS-20260824-001
     * PASS-20260824-002
     * PASS-20260824-003
     *
     * Old format:
     * PASS-20260824-9005185538
     *
     * will be ignored.
     */
    @Query(value = """
            SELECT COALESCE(
                MAX(
                    CAST(
                        SUBSTRING(passno FROM '[0-9]{3}$')
                        AS INTEGER
                    )
                ),
                0
            )
            FROM visitor_meetings
            WHERE approvedmeetingdate = CAST(:approvedDate AS date)
              AND passno ~ (
                  '^PASS-' ||
                  TO_CHAR(CAST(:approvedDate AS date), 'YYYYMMDD') ||
                  '-[0-9]{3}$'
              )
            """, nativeQuery = true)
    Integer findMaxPassSequenceByDate(
            @Param("approvedDate") LocalDate approvedDate
    );

    Optional<VisitorMeeting>
    findByMeetingIdAndAcceptFlag(
            Integer meetingId,
            String acceptFlag
    );

    /*
     * Find participant's visitor meeting using
     * Employee Meeting ID + participant mobile number.
     */
    Optional<VisitorMeeting>
    findFirstByEmployeeMeetingIdAndMobileNoOrderByMeetingIdDesc(
            Long employeeMeetingId,
            String mobileNo
    );
}
//package com.vms_backend.vms_backend.repository;
//
//import java.time.LocalDate;
//import java.util.List;
//import java.util.Optional;
//
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
//
//import com.vms_backend.vms_backend.entity.VisitorMeeting;
//
//public interface VisitorMeetingRepository
//        extends JpaRepository<VisitorMeeting, Integer> {
//
//    List<VisitorMeeting> findByMobileNo(String mobileNo);
//
//    List<VisitorMeeting> findByHostId(String hostId);
//
//    List<VisitorMeeting> findByHostIdOrderByMeetingIdDesc(String hostId);
//
//    List<VisitorMeeting> findAllByOrderByMeetingIdDesc();
//
//    Optional<VisitorMeeting>
//    findFirstByHostIdAndMobileNoOrderByMeetingIdDesc(
//            String hostId,
//            String mobileNo
//    );
//
//    Optional<VisitorMeeting>
//    findFirstByHostIdOrderByMeetingIdDesc(
//            String hostId
//    );
//
//    @Query("""
//            SELECT vm
//            FROM VisitorMeeting vm
//            WHERE vm.mobileNo = :mobileNo
//              AND vm.acceptFlag = 'Y'
//              AND vm.approvedMeetingDate = :today
//            ORDER BY vm.approvedMeetingTime DESC
//            """)
//    List<VisitorMeeting> findAcceptedMeetingsForToday(
//            @Param("mobileNo") String mobileNo,
//            @Param("today") LocalDate today
//    );
//
//    /*
//     * Get maximum 3-digit pass sequence for the given date.
//     *
//     * Valid:
//     * PASS-20260824-001
//     * PASS-20260824-002
//     * PASS-20260824-003
//     *
//     * Old format:
//     * PASS-20260824-9005185538
//     *
//     * will be ignored.
//     */
//    @Query(value = """
//            SELECT COALESCE(
//                MAX(
//                    CAST(
//                        SUBSTRING(passno FROM '[0-9]{3}$')
//                        AS INTEGER
//                    )
//                ),
//                0
//            )
//            FROM visitor_meetings
//            WHERE approvedmeetingdate = CAST(:approvedDate AS date)
//              AND passno ~ (
//                  '^PASS-' ||
//                  TO_CHAR(CAST(:approvedDate AS date), 'YYYYMMDD') ||
//                  '-[0-9]{3}$'
//              )
//            """, nativeQuery = true)
//    Integer findMaxPassSequenceByDate(
//            @Param("approvedDate") LocalDate approvedDate
//    );
//    Optional<VisitorMeeting>
//    findByMeetingIdAndAcceptFlag(
//            Integer meetingId,
//            String acceptFlag
//    );
//
//    /*
//     * Find participant's visitor meeting using
//     * Employee Meeting ID + participant mobile number.
//     */
//    Optional<VisitorMeeting>
//    findFirstByEmployeeMeetingIdAndMobileNoOrderByMeetingIdDesc(
//            Long employeeMeetingId,
//            String mobileNo
//    );
//}