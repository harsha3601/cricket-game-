package com.example.data

object SeedData {

    fun createInitialTeams(): List<Team> = listOf(
        Team(
            id = "CSK",
            shortName = "CSK",
            name = "Chennai Super Kings",
            city = "Chennai",
            stadium = "M.A. Chidambaram Stadium",
            primaryColorHex = 0xFFFACC15,
            secondaryColorHex = 0xFF1D4ED8
        ),
        Team(
            id = "MI",
            shortName = "MI",
            name = "Mumbai Indians",
            city = "Mumbai",
            stadium = "Wankhede Stadium",
            primaryColorHex = 0xFF004BA0,
            secondaryColorHex = 0xFFD1AB3E
        ),
        Team(
            id = "RCB",
            shortName = "RCB",
            name = "Royal Challengers Bengaluru",
            city = "Bengaluru",
            stadium = "M. Chinnaswamy Stadium",
            primaryColorHex = 0xFFDC2626,
            secondaryColorHex = 0xFFEAB308
        ),
        Team(
            id = "KKR",
            shortName = "KKR",
            name = "Kolkata Knight Riders",
            city = "Kolkata",
            stadium = "Eden Gardens",
            primaryColorHex = 0xFF5B21B6,
            secondaryColorHex = 0xFFF5C542
        ),
        Team(
            id = "SRH",
            shortName = "SRH",
            name = "Sunrisers Hyderabad",
            city = "Hyderabad",
            stadium = "Rajiv Gandhi Stadium",
            primaryColorHex = 0xFFEA580C,
            secondaryColorHex = 0xFF1E293B
        ),
        Team(
            id = "RR",
            shortName = "RR",
            name = "Rajasthan Royals",
            city = "Jaipur",
            stadium = "Sawai Mansingh Stadium",
            primaryColorHex = 0xFFEC4899,
            secondaryColorHex = 0xFF1E3A8A
        ),
        Team(
            id = "DC",
            shortName = "DC",
            name = "Delhi Capitals",
            city = "Delhi",
            stadium = "Arun Jaitley Stadium",
            primaryColorHex = 0xFF2563EB,
            secondaryColorHex = 0xFFEF4444
        ),
        Team(
            id = "PBKS",
            shortName = "PBKS",
            name = "Punjab Kings",
            city = "Mohali",
            stadium = "PCA Stadium",
            primaryColorHex = 0xFFB91C1C,
            secondaryColorHex = 0xFFCBD5E1
        ),
        Team(
            id = "LSG",
            shortName = "LSG",
            name = "Lucknow Super Giants",
            city = "Lucknow",
            stadium = "Ekana Cricket Stadium",
            primaryColorHex = 0xFF06B6D4,
            secondaryColorHex = 0xFFF97316
        ),
        Team(
            id = "GT",
            shortName = "GT",
            name = "Gujarat Titans",
            city = "Ahmedabad",
            stadium = "Narendra Modi Stadium",
            primaryColorHex = 0xFF0F2C59,
            secondaryColorHex = 0xFFD4AF37
        )
    )

    private fun p(
        id: String,
        name: String,
        role: PlayerRole,
        bat: Int,
        bowl: Int,
        pow: Int,
        tim: Int,
        style: BowlingStyle,
        base: Double,
        overseas: Boolean,
        country: String,
        teamId: String? = null,
        retainedPrice: Double = 0.0
    ) = Player(
        id = id,
        name = name,
        role = role,
        batting = bat,
        bowling = bowl,
        power = pow,
        timing = tim,
        bowlingStyle = style,
        basePriceCr = base,
        isOverseas = overseas,
        country = country,
        teamId = teamId,
        soldPriceCr = retainedPrice,
        isRetained = teamId != null
    )

    /**
     * 100 retained core players (10 per franchise: balanced XI-ready squad)
     * plus 40 marquee & emerging Auction Pool stars to bid on!
     */
    fun createInitialPlayers(): List<Player> = listOf(
        // === CSK ===
        p("csk_1", "R. Gaikwad", PlayerRole.BAT, 89, 25, 80, 92, BowlingStyle.NONE, 2.0, false, "IND", "CSK", 14.0),
        p("csk_2", "S. Dube", PlayerRole.ALL, 84, 62, 93, 80, BowlingStyle.MEDIUM_SWING, 2.0, false, "IND", "CSK", 10.0),
        p("csk_3", "R. Jadeja", PlayerRole.ALL, 81, 87, 83, 84, BowlingStyle.OFF_SPIN, 2.0, false, "IND", "CSK", 12.0),
        p("csk_4", "M.S. Dhoni", PlayerRole.WK, 82, 18, 90, 86, BowlingStyle.NONE, 2.0, false, "IND", "CSK", 4.0),
        p("csk_5", "D. Conway", PlayerRole.WK, 86, 15, 79, 90, BowlingStyle.NONE, 2.0, true, "NZ", "CSK", 6.0),
        p("csk_6", "M. Pathirana", PlayerRole.BOWL, 28, 89, 36, 30, BowlingStyle.FAST, 2.0, true, "SL", "CSK", 8.0),
        p("csk_7", "D. Chahar", PlayerRole.BOWL, 42, 81, 48, 45, BowlingStyle.MEDIUM_SWING, 1.5, false, "IND", "CSK", 5.0),
        p("csk_8", "T. Deshpande", PlayerRole.BOWL, 30, 79, 38, 32, BowlingStyle.FAST, 1.0, false, "IND", "CSK", 3.5),
        p("csk_9", "S. Rizvi", PlayerRole.BAT, 75, 22, 79, 74, BowlingStyle.NONE, 1.0, false, "IND", "CSK", 2.0),
        p("csk_10", "M. Santner", PlayerRole.ALL, 67, 83, 66, 70, BowlingStyle.OFF_SPIN, 1.5, true, "NZ", "CSK", 3.5),

        // === MI ===
        p("mi_1", "R. Sharma", PlayerRole.BAT, 90, 22, 92, 91, BowlingStyle.NONE, 2.0, false, "IND", "MI", 14.0),
        p("mi_2", "S. Yadav", PlayerRole.BAT, 93, 20, 91, 95, BowlingStyle.NONE, 2.0, false, "IND", "MI", 13.0),
        p("mi_3", "H. Pandya", PlayerRole.ALL, 85, 82, 91, 83, BowlingStyle.FAST, 2.0, false, "IND", "MI", 12.0),
        p("mi_4", "J. Bumrah", PlayerRole.BOWL, 32, 96, 40, 34, BowlingStyle.FAST, 2.0, false, "IND", "MI", 15.0),
        p("mi_5", "T. Varma", PlayerRole.BAT, 85, 35, 82, 86, BowlingStyle.OFF_SPIN, 1.5, false, "IND", "MI", 6.0),
        p("mi_6", "I. Kishan", PlayerRole.WK, 83, 14, 86, 82, BowlingStyle.NONE, 2.0, false, "IND", "MI", 6.5),
        p("mi_7", "N. Dhir", PlayerRole.ALL, 75, 62, 78, 74, BowlingStyle.OFF_SPIN, 1.0, false, "IND", "MI", 2.5),
        p("mi_8", "P. Chawla", PlayerRole.BOWL, 34, 78, 38, 35, BowlingStyle.LEG_SPIN, 1.0, false, "IND", "MI", 2.0),
        p("mi_9", "G. Coetzee", PlayerRole.BOWL, 38, 82, 48, 36, BowlingStyle.FAST, 1.5, true, "SA", "MI", 4.0),
        p("mi_10", "T. David", PlayerRole.BAT, 82, 24, 95, 76, BowlingStyle.NONE, 2.0, true, "AUS", "MI", 5.0),

        // === RCB ===
        p("rcb_1", "V. Kohli", PlayerRole.BAT, 95, 25, 86, 96, BowlingStyle.NONE, 2.0, false, "IND", "RCB", 16.0),
        p("rcb_2", "R. Patidar", PlayerRole.BAT, 85, 20, 84, 86, BowlingStyle.NONE, 1.5, false, "IND", "RCB", 7.0),
        p("rcb_3", "G. Maxwell", PlayerRole.ALL, 86, 77, 94, 83, BowlingStyle.OFF_SPIN, 2.0, true, "AUS", "RCB", 10.0),
        p("rcb_4", "M. Siraj", PlayerRole.BOWL, 28, 87, 36, 30, BowlingStyle.FAST, 2.0, false, "IND", "RCB", 8.0),
        p("rcb_5", "J. Hazlewood", PlayerRole.BOWL, 26, 89, 34, 28, BowlingStyle.FAST, 2.0, true, "AUS", "RCB", 8.0),
        p("rcb_6", "J. Sharma", PlayerRole.WK, 79, 14, 83, 77, BowlingStyle.NONE, 1.5, false, "IND", "RCB", 4.0),
        p("rcb_7", "K. Pandya", PlayerRole.ALL, 70, 79, 72, 72, BowlingStyle.OFF_SPIN, 1.5, false, "IND", "RCB", 3.5),
        p("rcb_8", "Y. Dayal", PlayerRole.BOWL, 25, 80, 30, 26, BowlingStyle.MEDIUM_SWING, 1.0, false, "IND", "RCB", 3.5),
        p("rcb_9", "S. Ahmed", PlayerRole.ALL, 68, 74, 70, 69, BowlingStyle.OFF_SPIN, 1.0, false, "IND", "RCB", 2.0),
        p("rcb_10", "S. Prabhudessai", PlayerRole.BAT, 73, 25, 74, 74, BowlingStyle.NONE, 0.5, false, "IND", "RCB", 1.5),

        // === KKR ===
        p("kkr_1", "S. Iyer", PlayerRole.BAT, 88, 22, 83, 90, BowlingStyle.NONE, 2.0, false, "IND", "KKR", 12.0),
        p("kkr_2", "S. Narine", PlayerRole.ALL, 82, 91, 90, 79, BowlingStyle.OFF_SPIN, 2.0, true, "WI", "KKR", 11.0),
        p("kkr_3", "A. Russell", PlayerRole.ALL, 86, 81, 98, 78, BowlingStyle.FAST, 2.0, true, "WI", "KKR", 11.0),
        p("kkr_4", "R. Singh", PlayerRole.BAT, 86, 18, 92, 87, BowlingStyle.NONE, 1.5, false, "IND", "KKR", 9.0),
        p("kkr_5", "V. Chakravarthy", PlayerRole.BOWL, 24, 89, 28, 25, BowlingStyle.LEG_SPIN, 2.0, false, "IND", "KKR", 8.0),
        p("kkr_6", "H. Rana", PlayerRole.BOWL, 38, 82, 46, 36, BowlingStyle.FAST, 1.0, false, "IND", "KKR", 4.0),
        p("kkr_7", "R. Gurbaz", PlayerRole.WK, 81, 14, 86, 78, BowlingStyle.NONE, 1.5, true, "AFG", "KKR", 4.0),
        p("kkr_8", "V. Iyer", PlayerRole.ALL, 82, 62, 84, 81, BowlingStyle.MEDIUM_SWING, 1.5, false, "IND", "KKR", 5.5),
        p("kkr_9", "A. Raghuvanshi", PlayerRole.BAT, 76, 20, 75, 78, BowlingStyle.NONE, 1.0, false, "IND", "KKR", 2.0),
        p("kkr_10", "S. Arora", PlayerRole.BOWL, 26, 78, 32, 26, BowlingStyle.MEDIUM_SWING, 1.0, false, "IND", "KKR", 2.0),

        // === SRH ===
        p("srh_1", "T. Head", PlayerRole.BAT, 92, 44, 96, 90, BowlingStyle.OFF_SPIN, 2.0, true, "AUS", "SRH", 13.0),
        p("srh_2", "A. Sharma", PlayerRole.ALL, 88, 65, 93, 86, BowlingStyle.OFF_SPIN, 2.0, false, "IND", "SRH", 11.0),
        p("srh_3", "H. Klaasen", PlayerRole.WK, 92, 16, 97, 89, BowlingStyle.NONE, 2.0, true, "SA", "SRH", 14.0),
        p("srh_4", "P. Cummins", PlayerRole.BOWL, 62, 91, 70, 62, BowlingStyle.FAST, 2.0, true, "AUS", "SRH", 12.0),
        p("srh_5", "N. Reddy", PlayerRole.ALL, 82, 74, 84, 81, BowlingStyle.MEDIUM_SWING, 1.5, false, "IND", "SRH", 6.0),
        p("srh_6", "B. Kumar", PlayerRole.BOWL, 42, 85, 45, 44, BowlingStyle.MEDIUM_SWING, 1.5, false, "IND", "SRH", 5.0),
        p("srh_7", "T. Natarajan", PlayerRole.BOWL, 22, 84, 28, 22, BowlingStyle.FAST, 1.5, false, "IND", "SRH", 4.5),
        p("srh_8", "A. Samad", PlayerRole.BAT, 76, 28, 86, 72, BowlingStyle.NONE, 1.0, false, "IND", "SRH", 2.5),
        p("srh_9", "R. Tripathi", PlayerRole.BAT, 79, 20, 80, 78, BowlingStyle.NONE, 1.0, false, "IND", "SRH", 2.5),
        p("srh_10", "S. Markande", PlayerRole.BOWL, 28, 76, 32, 30, BowlingStyle.LEG_SPIN, 1.0, false, "IND", "SRH", 1.5),

        // === RR ===
        p("rr_1", "S. Samson", PlayerRole.WK, 89, 16, 90, 91, BowlingStyle.NONE, 2.0, false, "IND", "RR", 13.0),
        p("rr_2", "Y. Jaiswal", PlayerRole.BAT, 90, 26, 89, 91, BowlingStyle.LEG_SPIN, 2.0, false, "IND", "RR", 12.0),
        p("rr_3", "R. Parag", PlayerRole.ALL, 84, 62, 86, 82, BowlingStyle.OFF_SPIN, 1.5, false, "IND", "RR", 9.0),
        p("rr_4", "T. Boult", PlayerRole.BOWL, 35, 90, 44, 34, BowlingStyle.MEDIUM_SWING, 2.0, true, "NZ", "RR", 9.0),
        p("rr_5", "Y. Chahal", PlayerRole.BOWL, 26, 90, 28, 28, BowlingStyle.LEG_SPIN, 2.0, false, "IND", "RR", 8.0),
        p("rr_6", "D. Jurel", PlayerRole.WK, 80, 14, 79, 82, BowlingStyle.NONE, 1.5, false, "IND", "RR", 5.0),
        p("rr_7", "S. Hetmyer", PlayerRole.BAT, 83, 18, 92, 80, BowlingStyle.NONE, 1.5, true, "WI", "RR", 5.5),
        p("rr_8", "S. Sharma", PlayerRole.BOWL, 26, 83, 30, 26, BowlingStyle.MEDIUM_SWING, 1.5, false, "IND", "RR", 4.0),
        p("rr_9", "R. Ashwin", PlayerRole.ALL, 68, 84, 66, 70, BowlingStyle.OFF_SPIN, 1.5, false, "IND", "RR", 4.5),
        p("rr_10", "A. Khan", PlayerRole.BOWL, 30, 81, 40, 28, BowlingStyle.FAST, 1.0, false, "IND", "RR", 3.5),

        // === DC ===
        p("dc_1", "R. Pant", PlayerRole.WK, 90, 14, 93, 88, BowlingStyle.NONE, 2.0, false, "IND", "DC", 15.0),
        p("dc_2", "A. Patel", PlayerRole.ALL, 81, 88, 84, 82, BowlingStyle.OFF_SPIN, 2.0, false, "IND", "DC", 12.0),
        p("dc_3", "K. Yadav", PlayerRole.BOWL, 34, 92, 36, 36, BowlingStyle.LEG_SPIN, 2.0, false, "IND", "DC", 11.0),
        p("dc_4", "T. Stubbs", PlayerRole.WK, 85, 45, 92, 83, BowlingStyle.OFF_SPIN, 1.5, true, "SA", "DC", 7.0),
        p("dc_5", "J. Fraser-McGurk", PlayerRole.BAT, 83, 20, 94, 79, BowlingStyle.NONE, 1.5, true, "AUS", "DC", 5.5),
        p("dc_6", "M. Kumar", PlayerRole.BOWL, 24, 82, 28, 24, BowlingStyle.MEDIUM_SWING, 1.0, false, "IND", "DC", 3.5),
        p("dc_7", "K. Ahmed", PlayerRole.BOWL, 24, 82, 28, 25, BowlingStyle.MEDIUM_SWING, 1.5, false, "IND", "DC", 4.0),
        p("dc_8", "A. Porel", PlayerRole.WK, 77, 15, 78, 76, BowlingStyle.NONE, 1.0, false, "IND", "DC", 2.5),
        p("dc_9", "L. Yadav", PlayerRole.ALL, 69, 68, 72, 68, BowlingStyle.OFF_SPIN, 1.0, false, "IND", "DC", 2.0),
        p("dc_10", "I. Sharma", PlayerRole.BOWL, 26, 78, 32, 26, BowlingStyle.FAST, 1.0, false, "IND", "DC", 2.0),

        // === PBKS ===
        p("pbks_1", "A. Singh", PlayerRole.BOWL, 26, 89, 30, 26, BowlingStyle.FAST, 2.0, false, "IND", "PBKS", 11.0),
        p("pbks_2", "L. Livingstone", PlayerRole.ALL, 85, 73, 97, 81, BowlingStyle.LEG_SPIN, 2.0, true, "ENG", "PBKS", 9.0),
        p("pbks_3", "S. Curran", PlayerRole.ALL, 79, 84, 80, 78, BowlingStyle.MEDIUM_SWING, 2.0, true, "ENG", "PBKS", 9.0),
        p("pbks_4", "S. Singh", PlayerRole.BAT, 82, 26, 86, 82, BowlingStyle.NONE, 1.5, false, "IND", "PBKS", 5.0),
        p("pbks_5", "P. Singh", PlayerRole.WK, 80, 14, 84, 78, BowlingStyle.NONE, 1.5, false, "IND", "PBKS", 4.0),
        p("pbks_6", "K. Rabada", PlayerRole.BOWL, 38, 88, 48, 35, BowlingStyle.FAST, 2.0, true, "SA", "PBKS", 8.0),
        p("pbks_7", "H. Brar", PlayerRole.ALL, 68, 78, 72, 69, BowlingStyle.OFF_SPIN, 1.0, false, "IND", "PBKS", 3.0),
        p("pbks_8", "A. Sharma", PlayerRole.BAT, 76, 18, 88, 72, BowlingStyle.NONE, 1.0, false, "IND", "PBKS", 3.0),
        p("pbks_9", "R. Chahar", PlayerRole.BOWL, 30, 80, 34, 30, BowlingStyle.LEG_SPIN, 1.5, false, "IND", "PBKS", 4.0),
        p("pbks_10", "H. Patel", PlayerRole.BOWL, 38, 83, 44, 36, BowlingStyle.MEDIUM_SWING, 1.5, false, "IND", "PBKS", 5.0),

        // === LSG ===
        p("lsg_1", "N. Pooran", PlayerRole.WK, 90, 16, 97, 88, BowlingStyle.NONE, 2.0, true, "WI", "LSG", 14.0),
        p("lsg_2", "KL. Rahul", PlayerRole.WK, 89, 14, 84, 92, BowlingStyle.NONE, 2.0, false, "IND", "LSG", 12.0),
        p("lsg_3", "M. Stoinis", PlayerRole.ALL, 84, 77, 92, 82, BowlingStyle.MEDIUM_SWING, 2.0, true, "AUS", "LSG", 8.5),
        p("lsg_4", "R. Bishnoi", PlayerRole.BOWL, 28, 88, 32, 28, BowlingStyle.LEG_SPIN, 2.0, false, "IND", "LSG", 9.0),
        p("lsg_5", "M. Yadav", PlayerRole.BOWL, 26, 86, 30, 26, BowlingStyle.FAST, 1.5, false, "IND", "LSG", 7.0),
        p("lsg_6", "A. Badoni", PlayerRole.BAT, 79, 28, 79, 80, BowlingStyle.OFF_SPIN, 1.0, false, "IND", "LSG", 3.5),
        p("lsg_7", "M. Khan", PlayerRole.BOWL, 26, 81, 32, 26, BowlingStyle.MEDIUM_SWING, 1.5, false, "IND", "LSG", 4.0),
        p("lsg_8", "D. Hooda", PlayerRole.ALL, 75, 60, 81, 74, BowlingStyle.OFF_SPIN, 1.0, false, "IND", "LSG", 3.0),
        p("lsg_9", "Q. de Kock", PlayerRole.WK, 85, 14, 86, 86, BowlingStyle.NONE, 2.0, true, "SA", "LSG", 6.5),
        p("lsg_10", "Y. Thakur", PlayerRole.BOWL, 24, 78, 28, 24, BowlingStyle.FAST, 1.0, false, "IND", "LSG", 2.5),

        // === GT ===
        p("gt_1", "S. Gill", PlayerRole.BAT, 91, 20, 86, 94, BowlingStyle.NONE, 2.0, false, "IND", "GT", 14.0),
        p("gt_2", "R. Khan", PlayerRole.BOWL, 68, 95, 78, 66, BowlingStyle.LEG_SPIN, 2.0, true, "AFG", "GT", 14.0),
        p("gt_3", "B. Sai Sudharsan", PlayerRole.BAT, 86, 20, 80, 90, BowlingStyle.NONE, 1.5, false, "IND", "GT", 8.0),
        p("gt_4", "M. Shami", PlayerRole.BOWL, 28, 91, 34, 28, BowlingStyle.FAST, 2.0, false, "IND", "GT", 10.0),
        p("gt_5", "R. Tewatia", PlayerRole.ALL, 78, 64, 87, 79, BowlingStyle.LEG_SPIN, 1.5, false, "IND", "GT", 5.0),
        p("gt_6", "D. Miller", PlayerRole.BAT, 86, 18, 92, 85, BowlingStyle.NONE, 2.0, true, "SA", "GT", 7.0),
        p("gt_7", "W. Saha", PlayerRole.WK, 75, 14, 74, 77, BowlingStyle.NONE, 1.0, false, "IND", "GT", 3.0),
        p("gt_8", "N. Ahmad", PlayerRole.BOWL, 24, 84, 28, 26, BowlingStyle.LEG_SPIN, 1.5, true, "AFG", "GT", 5.0),
        p("gt_9", "S. Khan", PlayerRole.BAT, 76, 30, 88, 72, BowlingStyle.OFF_SPIN, 1.0, false, "IND", "GT", 3.0),
        p("gt_10", "U. Yadav", PlayerRole.BOWL, 32, 79, 40, 30, BowlingStyle.FAST, 1.0, false, "IND", "GT", 2.5),

        // === MEGA AUCTION POOL (30 Marquee & Rising Stars to Draft!) ===
        p("auc_1", "J. Buttler", PlayerRole.WK, 93, 16, 94, 92, BowlingStyle.NONE, 2.0, true, "ENG"),
        p("auc_2", "M. Starc", PlayerRole.BOWL, 42, 92, 54, 38, BowlingStyle.FAST, 2.0, true, "AUS"),
        p("auc_3", "K. Williamson", PlayerRole.BAT, 88, 26, 76, 94, BowlingStyle.OFF_SPIN, 2.0, true, "NZ"),
        p("auc_4", "B. Stokes", PlayerRole.ALL, 86, 84, 89, 86, BowlingStyle.MEDIUM_SWING, 2.0, true, "ENG"),
        p("auc_5", "G. Phillips", PlayerRole.ALL, 85, 68, 91, 82, BowlingStyle.OFF_SPIN, 1.5, true, "NZ"),
        p("auc_6", "W. Hasaranga", PlayerRole.ALL, 66, 89, 72, 66, BowlingStyle.LEG_SPIN, 1.5, true, "SL"),
        p("auc_7", "J. Archer", PlayerRole.BOWL, 48, 91, 66, 44, BowlingStyle.FAST, 2.0, true, "ENG"),
        p("auc_8", "S. Afridi", PlayerRole.BOWL, 38, 90, 50, 36, BowlingStyle.FAST, 2.0, true, "PAK"),
        p("auc_9", "F. du Plessis", PlayerRole.BAT, 87, 18, 86, 88, BowlingStyle.NONE, 1.5, true, "SA"),
        p("auc_10", "P. Salt", PlayerRole.WK, 86, 14, 92, 83, BowlingStyle.NONE, 1.5, true, "ENG"),
        p("auc_11", "I. Kishore", PlayerRole.BAT, 78, 20, 80, 79, BowlingStyle.NONE, 0.5, false, "IND"),
        p("auc_12", "R. Chawla", PlayerRole.BOWL, 28, 79, 32, 30, BowlingStyle.LEG_SPIN, 0.5, false, "IND"),
        p("auc_13", "S. Thakur", PlayerRole.ALL, 64, 81, 74, 62, BowlingStyle.MEDIUM_SWING, 1.5, false, "IND"),
        p("auc_14", "M. Agarawal", PlayerRole.BAT, 80, 20, 79, 82, BowlingStyle.NONE, 1.0, false, "IND"),
        p("auc_15", "P. Shaw", PlayerRole.BAT, 82, 16, 86, 81, BowlingStyle.NONE, 1.5, false, "IND"),
        p("auc_16", "V. Shankar", PlayerRole.ALL, 74, 66, 76, 75, BowlingStyle.MEDIUM_SWING, 1.0, false, "IND"),
        p("auc_17", "D. Karthik", PlayerRole.WK, 83, 14, 88, 84, BowlingStyle.NONE, 1.5, false, "IND"),
        p("auc_18", "W. Sundar", PlayerRole.ALL, 74, 81, 72, 76, BowlingStyle.OFF_SPIN, 1.5, false, "IND"),
        p("auc_19", "K. Nair", PlayerRole.BAT, 77, 22, 75, 79, BowlingStyle.NONE, 0.5, false, "IND"),
        p("auc_20", "A. Mishra", PlayerRole.BOWL, 28, 78, 30, 30, BowlingStyle.LEG_SPIN, 0.5, false, "IND"),
        p("auc_21", "C. Green", PlayerRole.ALL, 85, 83, 91, 84, BowlingStyle.FAST, 2.0, true, "AUS"),
        p("auc_22", "M. Wood", PlayerRole.BOWL, 28, 89, 36, 26, BowlingStyle.FAST, 1.5, true, "ENG"),
        p("auc_23", "A. Zampa", PlayerRole.BOWL, 24, 88, 28, 26, BowlingStyle.LEG_SPIN, 1.5, true, "AUS"),
        p("auc_24", "D. Mitchell", PlayerRole.ALL, 84, 70, 86, 84, BowlingStyle.MEDIUM_SWING, 1.5, true, "NZ"),
        p("auc_25", "R. Powell", PlayerRole.BAT, 81, 35, 96, 76, BowlingStyle.MEDIUM_SWING, 1.5, true, "WI"),
        p("auc_26", "J. Behrendorff", PlayerRole.BOWL, 26, 82, 30, 26, BowlingStyle.MEDIUM_SWING, 1.0, true, "AUS"),
        p("auc_27", "N. Saini", PlayerRole.BOWL, 30, 80, 38, 28, BowlingStyle.FAST, 1.0, false, "IND"),
        p("auc_28", "R. Sai Kishore", PlayerRole.BOWL, 32, 82, 36, 32, BowlingStyle.OFF_SPIN, 1.0, false, "IND"),
        p("auc_29", "D. Padikkal", PlayerRole.BAT, 80, 18, 78, 82, BowlingStyle.NONE, 1.0, false, "IND"),
        p("auc_30", "S. Yadav Jr.", PlayerRole.ALL, 74, 76, 78, 75, BowlingStyle.LEG_SPIN, 0.5, false, "IND")
    )

    const val MEGA_AUCTION_PURSE_CR = 90.0

    fun hydrateTeamsWithInitialSquads(
        teams: List<Team>,
        players: List<Player>
    ): List<Team> {
        return teams.map { team ->
            val squad = players.filter { it.teamId == team.id }
            val spent = squad.sumOf { it.soldPriceCr }
            // Keep realistic remaining purse capped at 90 Cr
            val remaining = (MEGA_AUCTION_PURSE_CR - spent).coerceIn(22.0, MEGA_AUCTION_PURSE_CR)
            val orderedBat = squad.sortedByDescending {
                when (it.role) {
                    PlayerRole.BAT -> it.batting + 8
                    PlayerRole.WK -> it.batting + 5
                    PlayerRole.ALL -> it.batting + 2
                    PlayerRole.BOWL -> it.batting - 15
                }
            }.map { it.id }

            val orderedBowl = squad.filter { it.bowling >= 60 }
                .sortedByDescending { it.bowling }
                .map { it.id }
                .ifEmpty { squad.takeLast(4).map { it.id } }

            val allocations = mutableMapOf<String, Int>()
            val topBowlers = orderedBowl.take(5)
            topBowlers.forEachIndexed { idx, id ->
                allocations[id] = if (idx < 5) 4 else 0
            }

            val xi = orderedBat.take(11)
            val wk = squad.firstOrNull { it.role == PlayerRole.WK }?.id ?: xi.firstOrNull()
            val cap = orderedBat.firstOrNull()

            team.copy(
                purseRemainingCr = Math.round(remaining * 10.0) / 10.0,
                squadIds = squad.map { it.id },
                playingXiIds = xi,
                battingOrderIds = xi,
                bowlingOrderIds = orderedBowl,
                captainId = cap,
                wicketKeeperId = wk,
                overAllocations = allocations
            )
        }
    }

    /**
     * All-Players Mega Auction mode: every one of the 10 IPL teams starts with ₹90.0 Cr
     * and an empty squad, and ALL 130 players enter the auction block ordered by star rating.
     */
    fun createMegaAuctionTournament(
        userTeamId: String = "MI",
        hasSelectedFranchise: Boolean = true
    ): TournamentState {
        val teams = createInitialTeams().map {
            it.copy(
                purseRemainingCr = MEGA_AUCTION_PURSE_CR,
                squadIds = emptyList(),
                playingXiIds = emptyList(),
                battingOrderIds = emptyList(),
                bowlingOrderIds = emptyList(),
                captainId = null,
                wicketKeeperId = null,
                overAllocations = emptyMap()
            )
        }
        val players = createInitialPlayers()
            .map {
                it.copy(
                    teamId = null,
                    soldPriceCr = 0.0,
                    isRetained = false,
                    seasonRuns = 0,
                    seasonBalls = 0,
                    seasonWickets = 0,
                    seasonOversBowled = 0,
                    seasonRunsConceded = 0
                )
            }
            .sortedByDescending { it.overall }

        val poolIds = players.map { it.id }
        val firstPlayer = players.firstOrNull()
        val fixtures = SimulationEngine.generateLeagueFixtures(teams)

        return TournamentState(
            seasonYear = 2027,
            userTeamId = userTeamId,
            hasSelectedFranchise = hasSelectedFranchise,
            auctionAllPlayersMode = true,
            teams = teams,
            players = players,
            fixtures = fixtures,
            auction = AuctionState(
                isComplete = poolIds.isEmpty(),
                remainingPoolIds = poolIds.drop(1),
                currentPlayerId = firstPlayer?.id,
                currentBidCr = firstPlayer?.basePriceCr ?: 0.0,
                leadingTeamId = null,
                timerSeconds = 10,
                isUserPassed = false,
                logs = emptyList(),
                lastHammerMessage = if (firstPlayer != null) {
                    "₹90 Cr Mega Auction! Up first: ${firstPlayer.name} (${firstPlayer.role.shortLabel})"
                } else ""
            )
        )
    }

    fun createInitialTournament(
        userTeamId: String = "MI",
        hasSelectedFranchise: Boolean = false
    ): TournamentState {
        val rawTeams = createInitialTeams()
        val players = createInitialPlayers()
        val teams = hydrateTeamsWithInitialSquads(rawTeams, players)
        val auctionPool = players.filter { it.teamId == null }.sortedByDescending { it.overall }.map { it.id }
        val firstAuctionPlayer = players.find { it.id == auctionPool.firstOrNull() }
        val fixtures = SimulationEngine.generateLeagueFixtures(teams)

        return TournamentState(
            seasonYear = 2027,
            userTeamId = userTeamId,
            hasSelectedFranchise = hasSelectedFranchise,
            auctionAllPlayersMode = false,
            teams = teams,
            players = players,
            fixtures = fixtures,
            auction = AuctionState(
                isComplete = auctionPool.isEmpty(),
                remainingPoolIds = auctionPool.drop(1),
                currentPlayerId = firstAuctionPlayer?.id,
                currentBidCr = firstAuctionPlayer?.basePriceCr ?: 0.0,
                leadingTeamId = null,
                timerSeconds = 10,
                isUserPassed = false,
                logs = emptyList(),
                lastHammerMessage = if (firstAuctionPlayer != null) {
                    "Up next: ${firstAuctionPlayer.name} (${firstAuctionPlayer.role.shortLabel})"
                } else ""
            )
        )
    }
}
