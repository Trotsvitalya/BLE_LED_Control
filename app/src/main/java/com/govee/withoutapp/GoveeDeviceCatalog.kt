package com.govee.withoutapp

data class GoveeModelSpec(
    val scheme: String,
    val segments: Int,
    val brightnessMax: Int
)

object GoveeDeviceCatalog {
    private val specs: Map<String, GoveeModelSpec> = hashMapOf(
        "B7080" to GoveeModelSpec("h60a6", 4, 100),
        "B7081" to GoveeModelSpec("h60a6", 8, 100),
        "B7082" to GoveeModelSpec("h60a6", 6, 100),
        "H1162" to GoveeModelSpec("h60a6", 0, 100),
        "H1163" to GoveeModelSpec("h60a6", 0, 100),
        "H1167" to GoveeModelSpec("h60a6", 0, 100),
        "H1168" to GoveeModelSpec("h60a6", 0, 100),
        "H1401" to GoveeModelSpec("h6006", 0, 100),
        "H14A1" to GoveeModelSpec("h6006", 0, 100),
        "H14B1" to GoveeModelSpec("h6006", 0, 100),
        "H14C0" to GoveeModelSpec("h6006", 0, 100),
        "H14C1" to GoveeModelSpec("h6006", 0, 100),
        "H14C2" to GoveeModelSpec("h6006", 0, 100),
        "H1501" to GoveeModelSpec("h6006", 0, 100),
        "H1630" to GoveeModelSpec("h60a6", 1, 100),
        "H16C0" to GoveeModelSpec("h60a6", 7, 100),
        "H1A42" to GoveeModelSpec("h60a6", 5, 100),
        "H1A43" to GoveeModelSpec("h60a6", 15, 100),
        "H1A44" to GoveeModelSpec("h60a6", 15, 100),
        "H1A45" to GoveeModelSpec("h60a6", 30, 100),
        "H1AA2" to GoveeModelSpec("h60a6", 8, 100),
        "H1AA5" to GoveeModelSpec("h60a6", 10, 100),
        "H1AB1" to GoveeModelSpec("h60a6", 6, 100),
        "H1AB2" to GoveeModelSpec("h60a6", 10, 100),
        "H1AB3" to GoveeModelSpec("h60a6", 20, 100),
        "H1B6A" to GoveeModelSpec("h60a6", 7, 100),
        "H2A40" to GoveeModelSpec("h60a6", 14, 100),
        "H2A41" to GoveeModelSpec("h60a6", 14, 100),
        "H3010" to GoveeModelSpec("h3010", 15, 100),
        "H3011" to GoveeModelSpec("h3010", 15, 100),
        "H3012" to GoveeModelSpec("h3010", 15, 100),
        "H3013" to GoveeModelSpec("h3010", 15, 100),
        "H30D0" to GoveeModelSpec("h60a6", 30, 100),
        "H30D1" to GoveeModelSpec("h60a6", 30, 100),
        "H3200" to GoveeModelSpec("h60a6", 4, 100),
        "H3351" to GoveeModelSpec("h60a6", 1, 100),
        "H3401" to GoveeModelSpec("h60a6", 56, 100),
        "H3500" to GoveeModelSpec("h60a6", 4, 100),
        "H3501" to GoveeModelSpec("h60a6", 8, 100),
        "H3510" to GoveeModelSpec("h60a6", 8, 100),
        "H3511" to GoveeModelSpec("h60a6", 8, 100),
        "H3700" to GoveeModelSpec("h60a6", 4, 100),
        "H3751" to GoveeModelSpec("h60a6", 1, 100),
        "H3860" to GoveeModelSpec("h60a6", 0, 100),
        "H5080" to GoveeModelSpec("h60a6", 0, 100),
        "H5082" to GoveeModelSpec("h60a6", 0, 100),
        "H5083" to GoveeModelSpec("h60a6", 0, 100),
        "H5085" to GoveeModelSpec("h60a6", 0, 100),
        "H5089" to GoveeModelSpec("h60a6", 0, 100),
        "H5160" to GoveeModelSpec("h60a6", 0, 100),
        "H5161" to GoveeModelSpec("h60a6", 0, 100),
        "H6002" to GoveeModelSpec("h6006", 0, 100),
        "H6004" to GoveeModelSpec("h6006", 0, 100),
        "H6005" to GoveeModelSpec("h6006", 0, 100),
        "H6006" to GoveeModelSpec("h6006", 0, 100),
        "H6008" to GoveeModelSpec("h6006", 0, 100),
        "H6009" to GoveeModelSpec("h6006", 0, 100),
        "H600A" to GoveeModelSpec("h6006", 0, 100),
        "H600B" to GoveeModelSpec("h6006", 0, 100),
        "H600C" to GoveeModelSpec("h6006", 0, 100),
        "H600D" to GoveeModelSpec("h6006", 0, 100),
        "H6010" to GoveeModelSpec("h6006", 0, 100),
        "H6011" to GoveeModelSpec("h6006", 0, 100),
        "H6013" to GoveeModelSpec("h6006", 0, 100),
        "H601A" to GoveeModelSpec("h6006", 0, 100),
        "H601B" to GoveeModelSpec("h6006", 0, 100),
        "H601C" to GoveeModelSpec("h6006", 0, 100),
        "H601D" to GoveeModelSpec("h6006", 0, 100),
        "H6022" to GoveeModelSpec("h6006", 0, 100),
        "H6039" to GoveeModelSpec("h60a6", 12, 100),
        "H6042" to GoveeModelSpec("h60a6", 5, 100),
        "H6047" to GoveeModelSpec("h60a6", 10, 100),
        "H604B" to GoveeModelSpec("h60a6", 14, 100),
        "H604D" to GoveeModelSpec("h60a6", 14, 100),
        "H6050" to GoveeModelSpec("h6006", 0, 100),
        "H6051" to GoveeModelSpec("h6006", 0, 100),
        "H6052" to GoveeModelSpec("h6006", 0, 100),
        "H6055" to GoveeModelSpec("h6006", 0, 100),
        "H6057" to GoveeModelSpec("h6006", 0, 100),
        "H6058" to GoveeModelSpec("h6006", 0, 100),
        "H6059" to GoveeModelSpec("h6006", 0, 100),
        "H605C" to GoveeModelSpec("h60a6", 14, 100),
        "H6061" to GoveeModelSpec("h6061", 20, 100),
        "H6062" to GoveeModelSpec("h60a6", 33, 100),
        "H6063" to GoveeModelSpec("h6061", 20, 100),
        "H6065" to GoveeModelSpec("h6061", 20, 100),
        "H6066" to GoveeModelSpec("h6061", 25, 100),
        "H6067" to GoveeModelSpec("h6061", 20, 100),
        "H6069" to GoveeModelSpec("h6006", 1, 100),
        "H606A" to GoveeModelSpec("h6061", 21, 100),
        "H6071" to GoveeModelSpec("kelvin_v9", 1, 100),
        "H6073" to GoveeModelSpec("h6006", 0, 100),
        "H6075" to GoveeModelSpec("kelvin_v9", 1, 100),
        "H6078" to GoveeModelSpec("h6006", 0, 100),
        "H6087" to GoveeModelSpec("h60a6", 4, 100),
        "H6088" to GoveeModelSpec("h60a6", 6, 100),
        "H608A" to GoveeModelSpec("h60a6", 56, 100),
        "H608B" to GoveeModelSpec("h60a6", 56, 100),
        "H608C" to GoveeModelSpec("h60a6", 56, 100),
        "H608D" to GoveeModelSpec("h60a6", 56, 100),
        "H6097" to GoveeModelSpec("h60a6", 14, 100),
        "H6098" to GoveeModelSpec("h60a6", 14, 100),
        "H6099" to GoveeModelSpec("h60a6", 14, 100),
        "H60A1" to GoveeModelSpec("h60a6", 14, 100),
        "H60A4" to GoveeModelSpec("h60a6", 11, 100),
        "H60A6" to GoveeModelSpec("h60a6", 13, 100),
        "H60B1" to GoveeModelSpec("h60a6", 3, 100),
        "H6105" to GoveeModelSpec("legacy_02", 0, 100),
        "H6107" to GoveeModelSpec("legacy_02", 0, 100),
        "H610B" to GoveeModelSpec("h60a6", 14, 100),
        "H6118" to GoveeModelSpec("h6006", 0, 100),
        "H6121" to GoveeModelSpec("h6006", 0, 100),
        "H6129" to GoveeModelSpec("legacy_02", 0, 100),
        "H613G" to GoveeModelSpec("h6006", 0, 100),
        "H6141" to GoveeModelSpec("h6006", 0, 100),
        "H6142" to GoveeModelSpec("h6006", 0, 100),
        "H6154" to GoveeModelSpec("h6006", 0, 100),
        "H6165" to GoveeModelSpec("legacy_02", 0, 100),
        "H6166" to GoveeModelSpec("legacy_02", 0, 100),
        "H6167" to GoveeModelSpec("h60a6", 12, 100),
        "H6168" to GoveeModelSpec("h60a6", 15, 100),
        "H6169" to GoveeModelSpec("h60a6", 15, 100),
        "H616B" to GoveeModelSpec("h6006", 0, 100),
        "H616C" to GoveeModelSpec("h60a6", 15, 100),
        "H616D" to GoveeModelSpec("h60a6", 15, 100),
        "H616E" to GoveeModelSpec("h60a6", 15, 100),
        "H6170" to GoveeModelSpec("h6006", 0, 100),
        "H6172" to GoveeModelSpec("h60a6", 15, 100),
        "H6173" to GoveeModelSpec("h60a6", 15, 100),
        "H6175" to GoveeModelSpec("h60a6", 10, 100),
        "H6176" to GoveeModelSpec("h60a6", 15, 100),
        "H6178" to GoveeModelSpec("h6006", 0, 100),
        "H6179" to GoveeModelSpec("h6006", 0, 100),
        "H617A" to GoveeModelSpec("h60a6", 15, 100),
        "H617C" to GoveeModelSpec("h60a6", 15, 100),
        "H617E" to GoveeModelSpec("h60a6", 15, 100),
        "H617F" to GoveeModelSpec("h60a6", 15, 100),
        "H617G" to GoveeModelSpec("h60a6", 15, 100),
        "H6185" to GoveeModelSpec("legacy_02", 0, 100),
        "H6188" to GoveeModelSpec("h6006", 0, 100),
        "H618A" to GoveeModelSpec("h60a6", 15, 100),
        "H618C" to GoveeModelSpec("h60a6", 15, 100),
        "H618E" to GoveeModelSpec("h60a6", 15, 100),
        "H618F" to GoveeModelSpec("h60a6", 15, 100),
        "H618G" to GoveeModelSpec("h60a6", 15, 100),
        "H6192" to GoveeModelSpec("h6006", 0, 100),
        "H6194" to GoveeModelSpec("h6006", 0, 100),
        "H6195" to GoveeModelSpec("h6006", 0, 100),
        "H6196" to GoveeModelSpec("h6006", 0, 100),
        "H619A" to GoveeModelSpec("h60a6", 10, 100),
        "H619B" to GoveeModelSpec("h60a6", 15, 100),
        "H619C" to GoveeModelSpec("h60a6", 15, 100),
        "H619D" to GoveeModelSpec("h60a6", 15, 100),
        "H619E" to GoveeModelSpec("h60a6", 15, 100),
        "H619Z" to GoveeModelSpec("h60a6", 12, 100),
        "H61A0" to GoveeModelSpec("h60a6", 15, 100),
        "H61A1" to GoveeModelSpec("h60a6", 15, 100),
        "H61A2" to GoveeModelSpec("h60a6", 15, 100),
        "H61A3" to GoveeModelSpec("h60a6", 15, 100),
        "H61A5" to GoveeModelSpec("h60a6", 15, 100),
        "H61A8" to GoveeModelSpec("h60a6", 15, 100),
        "H61A9" to GoveeModelSpec("h60a6", 18, 100),
        "H61B0" to GoveeModelSpec("h60a6", 15, 100),
        "H61B1" to GoveeModelSpec("h60a6", 15, 100),
        "H61B2" to GoveeModelSpec("h60a6", 15, 100),
        "H61B3" to GoveeModelSpec("h60a6", 15, 100),
        "H61B5" to GoveeModelSpec("h60a6", 15, 100),
        "H61B6" to GoveeModelSpec("h60a6", 15, 100),
        "H61B8" to GoveeModelSpec("h60a6", 56, 100),
        "H61B9" to GoveeModelSpec("h60a6", 56, 100),
        "H61BA" to GoveeModelSpec("h60a6", 15, 100),
        "H61BC" to GoveeModelSpec("h60a6", 15, 100),
        "H61BE" to GoveeModelSpec("h60a6", 20, 100),
        "H61C2" to GoveeModelSpec("h60a6", 15, 100),
        "H61C3" to GoveeModelSpec("h60a6", 15, 100),
        "H61C5" to GoveeModelSpec("h60a6", 15, 100),
        "H61D2" to GoveeModelSpec("h60a6", 14, 100),
        "H61D3" to GoveeModelSpec("h60a6", 14, 100),
        "H61D4" to GoveeModelSpec("h60a6", 14, 100),
        "H61D5" to GoveeModelSpec("h60a6", 14, 100),
        "H61D6" to GoveeModelSpec("h60a6", 14, 100),
        "H61E0" to GoveeModelSpec("h60a6", 15, 100),
        "H61E1" to GoveeModelSpec("h60a6", 15, 100),
        "H61E5" to GoveeModelSpec("h60a6", 12, 100),
        "H61E6" to GoveeModelSpec("h60a6", 15, 100),
        "H61F2" to GoveeModelSpec("h60a6", 56, 100),
        "H61F5" to GoveeModelSpec("h60a6", 56, 100),
        "H61F6" to GoveeModelSpec("h60a6", 56, 100),
        "H6350" to GoveeModelSpec("h60a6", 1, 100),
        "H6351" to GoveeModelSpec("h60a6", 1, 100),
        "H6602" to GoveeModelSpec("h60a6", 14, 100),
        "H6604" to GoveeModelSpec("h60a6", 14, 100),
        "H6630" to GoveeModelSpec("h60a6", 0, 100),
        "H6631" to GoveeModelSpec("h60a6", 0, 100),
        "H6640" to GoveeModelSpec("h60a6", 14, 100),
        "H6641" to GoveeModelSpec("h60a6", 14, 100),
        "H6671" to GoveeModelSpec("h60a6", 14, 100),
        "H6672" to GoveeModelSpec("h60a6", 14, 100),
        "H6690" to GoveeModelSpec("h60a6", 14, 100),
        "H66A0" to GoveeModelSpec("h60a6", 14, 100),
        "H66A1" to GoveeModelSpec("h60a6", 14, 100),
        "H6800" to GoveeModelSpec("h6006", 1, 100),
        "H6840" to GoveeModelSpec("h6006", 0, 100),
        "H6841" to GoveeModelSpec("h6006", 0, 100),
        "H6842" to GoveeModelSpec("h6006", 0, 100),
        "H6843" to GoveeModelSpec("h6006", 0, 100),
        "H6850" to GoveeModelSpec("h60a6", 4, 100),
        "H6860" to GoveeModelSpec("h60a6", 10, 100),
        "H6861" to GoveeModelSpec("h60a6", 10, 100),
        "H6871" to GoveeModelSpec("h60a6", 15, 100),
        "H7004" to GoveeModelSpec("h60a6", 0, 100),
        "H7015" to GoveeModelSpec("h60a6", 30, 100),
        "H7016" to GoveeModelSpec("h60a6", 30, 100),
        "H7017" to GoveeModelSpec("h60a6", 0, 100),
        "H7020" to GoveeModelSpec("h60a6", 30, 100),
        "H7021" to GoveeModelSpec("h60a6", 30, 100),
        "H7025" to GoveeModelSpec("h60a6", 15, 100),
        "H7026" to GoveeModelSpec("h60a6", 56, 100),
        "H7027" to GoveeModelSpec("h60a6", 56, 100),
        "H7028" to GoveeModelSpec("h60a6", 30, 100),
        "H7029" to GoveeModelSpec("h60a6", 24, 100),
        "H702A" to GoveeModelSpec("h60a6", 56, 100),
        "H702B" to GoveeModelSpec("h60a6", 56, 100),
        "H702C" to GoveeModelSpec("h60a6", 56, 100),
        "H7033" to GoveeModelSpec("h60a6", 30, 100),
        "H7040" to GoveeModelSpec("h6006", 1, 100),
        "H7041" to GoveeModelSpec("h60a6", 50, 100),
        "H7042" to GoveeModelSpec("h60a6", 50, 100),
        "H7045" to GoveeModelSpec("h60a6", 10, 100),
        "H7046" to GoveeModelSpec("h60a6", 20, 100),
        "H7050" to GoveeModelSpec("h60a6", 15, 100),
        "H7051" to GoveeModelSpec("h60a6", 24, 100),
        "H7052" to GoveeModelSpec("h60a6", 15, 100),
        "H7053" to GoveeModelSpec("h60a6", 30, 100),
        "H7055" to GoveeModelSpec("h60a6", 4, 100),
        "H7056" to GoveeModelSpec("h60a6", 8, 100),
        "H7057" to GoveeModelSpec("h60a6", 4, 100),
        "H7058" to GoveeModelSpec("h60a6", 6, 100),
        "H705A" to GoveeModelSpec("h60a6", 56, 100),
        "H705B" to GoveeModelSpec("h60a6", 56, 100),
        "H705C" to GoveeModelSpec("h60a6", 56, 100),
        "H705D" to GoveeModelSpec("h60a6", 56, 100),
        "H705E" to GoveeModelSpec("h60a6", 56, 100),
        "H705F" to GoveeModelSpec("h60a6", 56, 100),
        "H7060" to GoveeModelSpec("h60a6", 4, 100),
        "H7061" to GoveeModelSpec("h60a6", 2, 100),
        "H7062" to GoveeModelSpec("h60a6", 6, 100),
        "H7063" to GoveeModelSpec("h60a6", 3, 100),
        "H7065" to GoveeModelSpec("h60a6", 2, 100),
        "H7066" to GoveeModelSpec("h60a6", 4, 100),
        "H7067" to GoveeModelSpec("h60a6", 56, 100),
        "H7068" to GoveeModelSpec("h60a6", 56, 100),
        "H7069" to GoveeModelSpec("h60a6", 56, 100),
        "H7070" to GoveeModelSpec("h60a6", 0, 100),
        "H7071" to GoveeModelSpec("h60a6", 0, 100),
        "H7072" to GoveeModelSpec("h60a6", 6, 100),
        "H7073" to GoveeModelSpec("h60a6", 0, 100),
        "H7075" to GoveeModelSpec("h60a6", 3, 100),
        "H7076" to GoveeModelSpec("h60a6", 4, 100),
        "H7078" to GoveeModelSpec("h60a6", 4, 100),
        "H707A" to GoveeModelSpec("h60a6", 6, 100),
        "H707B" to GoveeModelSpec("h60a6", 9, 100),
        "H707C" to GoveeModelSpec("h60a6", 12, 100),
        "H7084" to GoveeModelSpec("h60a6", 10, 100),
        "H7086" to GoveeModelSpec("h60a6", 4, 100),
        "H7087" to GoveeModelSpec("h60a6", 3, 100),
        "H7090" to GoveeModelSpec("h60a6", 6, 100),
        "H7092" to GoveeModelSpec("h60a6", 8, 100),
        "H7093" to GoveeModelSpec("h60a6", 2, 100),
        "H7094" to GoveeModelSpec("h60a6", 4, 100),
        "H70A1" to GoveeModelSpec("h60a6", 15, 100),
        "H70A2" to GoveeModelSpec("h60a6", 15, 100),
        "H70A3" to GoveeModelSpec("h60a6", 15, 100),
        "H70B1" to GoveeModelSpec("h6006", 0, 100),
        "H70B2" to GoveeModelSpec("h60a6", 0, 100),
        "H70B8" to GoveeModelSpec("h6006", 1, 100),
        "H70BC" to GoveeModelSpec("h6006", 0, 100),
        "H70C1" to GoveeModelSpec("h60a6", 10, 100),
        "H70C2" to GoveeModelSpec("h60a6", 10, 100),
        "H70C9" to GoveeModelSpec("h60a6", 20, 100),
        "H70CB" to GoveeModelSpec("h60a6", 10, 100),
        "H70D1" to GoveeModelSpec("h60a6", 10, 100),
        "H70D2" to GoveeModelSpec("h60a6", 10, 100),
        "H70D3" to GoveeModelSpec("h60a6", 10, 100),
        "H7310" to GoveeModelSpec("legacy_02", 0, 100),
        "H7312" to GoveeModelSpec("legacy_02", 0, 100),
        "H7317" to GoveeModelSpec("legacy_02", 0, 100),
        "H7318" to GoveeModelSpec("legacy_02", 0, 100),
        "H800B" to GoveeModelSpec("h6006", 0, 100),
        "H8015" to GoveeModelSpec("h6188", 0, 100),
        "H801A" to GoveeModelSpec("h6006", 0, 100),
        "H801B" to GoveeModelSpec("h60a6", 56, 100),
        "H801C" to GoveeModelSpec("h6006", 0, 100),
        "H801D" to GoveeModelSpec("h6006", 0, 100),
        "H8022" to GoveeModelSpec("h6006", 0, 100),
        "H8025" to GoveeModelSpec("h60a6", 15, 100),
        "H8026" to GoveeModelSpec("h60a6", 56, 100),
        "H802A" to GoveeModelSpec("h60a6", 15, 100),
        "H8057" to GoveeModelSpec("h60a6", 4, 100),
        "H805A" to GoveeModelSpec("h60a6", 56, 100),
        "H805B" to GoveeModelSpec("h60a6", 56, 100),
        "H805C" to GoveeModelSpec("h60a6", 56, 100),
        "H805D" to GoveeModelSpec("h60a6", 56, 100),
        "H8066" to GoveeModelSpec("h60a6", 4, 100),
        "H8067" to GoveeModelSpec("h60a6", 6, 100),
        "H8069" to GoveeModelSpec("h6006", 1, 100),
        "H808A" to GoveeModelSpec("h60a6", 56, 100),
        "H8098" to GoveeModelSpec("h60a6", 14, 100),
        "H80A1" to GoveeModelSpec("h60a6", 14, 100),
        "H80A4" to GoveeModelSpec("h60a6", 11, 100),
        "H80B5" to GoveeModelSpec("h60a6", 15, 100),
        "H80C5" to GoveeModelSpec("h60a6", 10, 100),
        "H80D1" to GoveeModelSpec("h60a6", 10, 100),
        "H8604" to GoveeModelSpec("h60a6", 14, 100),
        "H8630" to GoveeModelSpec("h60a6", 0, 100),
        "H8840" to GoveeModelSpec("h6006", 0, 100),
        "H8841" to GoveeModelSpec("h6006", 0, 100),
        "R1401" to GoveeModelSpec("h6006", 0, 100),
        "R14A1" to GoveeModelSpec("h6006", 0, 100),
        "R14B1" to GoveeModelSpec("h6006", 0, 100),
        "R14C0" to GoveeModelSpec("h6006", 0, 100),
        "R14C1" to GoveeModelSpec("h6006", 0, 100),
        "R14C2" to GoveeModelSpec("h6006", 0, 100),
        "R1501" to GoveeModelSpec("h6006", 0, 100),
        "R1630" to GoveeModelSpec("h60a6", 1, 100),
        "R2A80" to GoveeModelSpec("h60a6", 14, 100),
        "R2A81" to GoveeModelSpec("h60a6", 14, 100),
        "R617G" to GoveeModelSpec("h60a6", 15, 100),
        "R618D" to GoveeModelSpec("h60a6", 15, 100),
        "R6842" to GoveeModelSpec("h6006", 0, 100),
        "R6860" to GoveeModelSpec("h60a6", 10, 100),
        "R6861" to GoveeModelSpec("h60a6", 10, 100),
        "R6871" to GoveeModelSpec("h60a6", 15, 100),
        "R707A" to GoveeModelSpec("h60a6", 6, 100),
        "R707B" to GoveeModelSpec("h60a6", 9, 100),
        "R707C" to GoveeModelSpec("h60a6", 12, 100)
    )

    private val melkPrefixes = listOf(
        "MELK", "ELBU", "SHY-LAMPL", "BYC-", "SXY-", "GLX-", "HELK"
    )

    private val lotusPrefixes = listOf(
        "ELK-", "ELK~", "ELK_",
        "LED LIGHT STRIP", "CS-FANLED",
        "MHRS-", "YD-BLEDW", "OY-RGBW", "EL#",
        "JACKYLED", "KS03", "BLEDOM", "HILIGHT", "DUOCO", "LOTUS"
    )

    private val trionesPrefixes = listOf(
        "TRIONES", "LEDBLUE", "LEDBLE", "DREAM~", "QHM-", "LEDNET",
        "HAPPYLIGHTING", "ZENGGE", "SURPLIFE", "MAGICHUE", "LED_DMX", "DMX-",
        "IDL-", "ISP-", "IDEAL"
    )

    private val spSeriesPrefixes = listOf("SP110E", "SP105E", "SP107E", "SP108E")
    private val banlanxPrefixes = listOf("SP611E", "SP601E", "SP630E", "SP511E", "SP621E", "BANLANX")

    fun extractSku(name: String): String? {
        val up = name.uppercase()
        if (up.contains("PLAYBULB")) return "PLAYBULB"
        banlanxPrefixes.firstOrNull { up.contains(it) }?.let { return it }
        spSeriesPrefixes.firstOrNull { up.contains(it) }?.let { return it }
        if (trionesPrefixes.any { up.startsWith(it) || up.contains(it) }) {
            return up.split(":", "-", "~", "_").firstOrNull()?.take(14) ?: "Triones"
        }
        if (up.contains("BJ_LED") || up.contains("MOHUAN")) {
            return when {
                up.contains("BJ_LED_MHC") -> "BJ_LED_MHC"
                up.contains("BJ_LED_HC") -> "BJ_LED_HC"
                up.contains("BJ_LED_M") -> "BJ_LED_M"
                else -> "BJ_LED"
            }
        }
        if (melkPrefixes.any { up.startsWith(it) || up.contains(it) }) {
            return up.split("_", " ").firstOrNull()?.take(14) ?: "MELK"
        }
        if (lotusPrefixes.any { up.startsWith(it) || up.contains(it) }) {
            return up.split("_", " ", "~").firstOrNull()?.take(14) ?: "ELK-LED"
        }
        val m = Regex("(H[0-9A-Z]{3,5})").find(up)
        return m?.groupValues?.getOrNull(1)
    }

    fun specFor(name: String): GoveeModelSpec {
        val up = name.uppercase()
        if (up.contains("PLAYBULB")) {
            return GoveeModelSpec("playbulb", 1, 100)
        }
        if (banlanxPrefixes.any { up.contains(it) }) {
            return GoveeModelSpec("banlanx", 1, 100)
        }
        if (spSeriesPrefixes.any { up.contains(it) }) {
            return GoveeModelSpec("sp110e", 1, 255)
        }
        if (trionesPrefixes.any { up.startsWith(it) || up.contains(it) }) {
            return GoveeModelSpec("triones", 1, 100)
        }
        if (up.contains("BJ_LED") || up.contains("MOHUAN")) {
            return GoveeModelSpec("mohuan", 1, 100)
        }
        if (melkPrefixes.any { up.startsWith(it) || up.contains(it) }) {
            return GoveeModelSpec("melk", 1, 100)
        }
        if (lotusPrefixes.any { up.startsWith(it) || up.contains(it) }) {
            return GoveeModelSpec("lotus", 1, 100)
        }
        val sku = extractSku(name)
        if (sku != null) {
            specs[sku]?.let { return it }
        }
        val low = name.lowercase()
        return if (low.contains("h70") || low.contains("h61a") || low.contains("h61e") || low.contains("h60a")) {
            GoveeModelSpec("h60a6", 10, 100)
        } else {
            GoveeModelSpec("legacy_02", 0, 255)
        }
    }
}
