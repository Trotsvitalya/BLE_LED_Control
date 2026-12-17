import Foundation

struct LedModelSpec: Equatable {
    let scheme: String
    let segments: Int
    let brightnessMax: Int
    let brightnessMin: Int
    let powerMode: String

    init(scheme: String, segments: Int, brightnessMax: Int, brightnessMin: Int = 1, powerMode: String = "switch") {
        self.scheme = scheme
        self.segments = segments
        self.brightnessMax = brightnessMax
        self.brightnessMin = brightnessMin
        self.powerMode = powerMode
    }
}

enum DeviceCatalog {
    static let specs: [String: LedModelSpec] = [
        "B7080": LedModelSpec(scheme: "h60a6", segments: 4, brightnessMax: 100),
        "B7081": LedModelSpec(scheme: "h60a6", segments: 8, brightnessMax: 100),
        "B7082": LedModelSpec(scheme: "h60a6", segments: 6, brightnessMax: 100),
        "H1162": LedModelSpec(scheme: "h60a6", segments: 0, brightnessMax: 100),
        "H1163": LedModelSpec(scheme: "h60a6", segments: 0, brightnessMax: 100),
        "H1167": LedModelSpec(scheme: "h60a6", segments: 0, brightnessMax: 100),
        "H1168": LedModelSpec(scheme: "h60a6", segments: 0, brightnessMax: 100),
        "H1232": LedModelSpec(scheme: "h60a6", segments: 17, brightnessMax: 100),
        "H1252": LedModelSpec(scheme: "h60a6", segments: 17, brightnessMax: 100),
        "H1270": LedModelSpec(scheme: "h60a6", segments: 13, brightnessMax: 100),
        "H1401": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H14A1": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H14B1": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H14C0": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H14C1": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H14C2": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H1501": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H1630": LedModelSpec(scheme: "h60a6", segments: 1, brightnessMax: 100),
        "H16C0": LedModelSpec(scheme: "h60a6", segments: 7, brightnessMax: 100),
        "H1741": LedModelSpec(scheme: "h60a6", segments: 8, brightnessMax: 100),
        "H1A42": LedModelSpec(scheme: "h60a6", segments: 5, brightnessMax: 100),
        "H1A43": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H1A44": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H1A45": LedModelSpec(scheme: "h60a6", segments: 30, brightnessMax: 100),
        "H1AA2": LedModelSpec(scheme: "h60a6", segments: 8, brightnessMax: 100),
        "H1AA5": LedModelSpec(scheme: "h60a6", segments: 10, brightnessMax: 100),
        "H1AB1": LedModelSpec(scheme: "h60a6", segments: 6, brightnessMax: 100),
        "H1AB2": LedModelSpec(scheme: "h60a6", segments: 10, brightnessMax: 100),
        "H1AB3": LedModelSpec(scheme: "h60a6", segments: 20, brightnessMax: 100),
        "H1B6A": LedModelSpec(scheme: "h60a6", segments: 7, brightnessMax: 100),
        "H2A40": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "H2A41": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "H3010": LedModelSpec(scheme: "h3010", segments: 15, brightnessMax: 100),
        "H3011": LedModelSpec(scheme: "h3010", segments: 15, brightnessMax: 100),
        "H3012": LedModelSpec(scheme: "h3010", segments: 15, brightnessMax: 100),
        "H3013": LedModelSpec(scheme: "h3010", segments: 15, brightnessMax: 100),
        "H30D0": LedModelSpec(scheme: "h60a6", segments: 30, brightnessMax: 100),
        "H30D1": LedModelSpec(scheme: "h60a6", segments: 30, brightnessMax: 100),
        "H3200": LedModelSpec(scheme: "h60a6", segments: 4, brightnessMax: 100),
        "H3351": LedModelSpec(scheme: "h60a6", segments: 1, brightnessMax: 100),
        "H3401": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H3500": LedModelSpec(scheme: "h60a6", segments: 4, brightnessMax: 100),
        "H3501": LedModelSpec(scheme: "h60a6", segments: 8, brightnessMax: 100),
        "H3510": LedModelSpec(scheme: "h60a6", segments: 8, brightnessMax: 100),
        "H3511": LedModelSpec(scheme: "h60a6", segments: 8, brightnessMax: 100),
        "H3700": LedModelSpec(scheme: "h60a6", segments: 4, brightnessMax: 100),
        "H3751": LedModelSpec(scheme: "h60a6", segments: 1, brightnessMax: 100),
        "H3860": LedModelSpec(scheme: "h60a6", segments: 0, brightnessMax: 100),
        "H5080": LedModelSpec(scheme: "h60a6", segments: 0, brightnessMax: 100, brightnessMin: 1, powerMode: "relay_outlet0"),
        "H5082": LedModelSpec(scheme: "h60a6", segments: 0, brightnessMax: 100, brightnessMin: 1, powerMode: "relay_all"),
        "H5083": LedModelSpec(scheme: "h60a6", segments: 0, brightnessMax: 100, brightnessMin: 1, powerMode: "relay_outlet0"),
        "H5085": LedModelSpec(scheme: "h60a6", segments: 0, brightnessMax: 100, brightnessMin: 1, powerMode: "relay_outlet0"),
        "H5089": LedModelSpec(scheme: "h60a6", segments: 0, brightnessMax: 100, brightnessMin: 1, powerMode: "total_switch"),
        "H5160": LedModelSpec(scheme: "h60a6", segments: 0, brightnessMax: 100, brightnessMin: 1, powerMode: "relay_all"),
        "H5161": LedModelSpec(scheme: "h60a6", segments: 0, brightnessMax: 100, brightnessMin: 1, powerMode: "relay_all"),
        "H6002": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6004": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6005": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 254, brightnessMin: 20),
        "H6006": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6008": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6009": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H600A": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H600B": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H600C": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H600D": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6010": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6011": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6013": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H601A": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H601B": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H601C": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H601D": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6022": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6039": LedModelSpec(scheme: "h60a6", segments: 12, brightnessMax: 100),
        "H6042": LedModelSpec(scheme: "h60a6", segments: 5, brightnessMax: 100),
        "H6047": LedModelSpec(scheme: "h60a6", segments: 10, brightnessMax: 100),
        "H604B": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "H604D": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "H6050": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6051": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6052": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6055": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6057": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100, brightnessMin: 1, powerMode: "light_switch"),
        "H6058": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6059": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H605C": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "H6061": LedModelSpec(scheme: "h6061", segments: 20, brightnessMax: 100),
        "H6062": LedModelSpec(scheme: "h60a6", segments: 33, brightnessMax: 100),
        "H6063": LedModelSpec(scheme: "h6061", segments: 20, brightnessMax: 100),
        "H6065": LedModelSpec(scheme: "h6061", segments: 20, brightnessMax: 100),
        "H6066": LedModelSpec(scheme: "h6061", segments: 25, brightnessMax: 100),
        "H6067": LedModelSpec(scheme: "h6061", segments: 20, brightnessMax: 100),
        "H6069": LedModelSpec(scheme: "h6006", segments: 1, brightnessMax: 100),
        "H606A": LedModelSpec(scheme: "h6061", segments: 21, brightnessMax: 100),
        "H6071": LedModelSpec(scheme: "kelvin_v9", segments: 1, brightnessMax: 100),
        "H6073": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6075": LedModelSpec(scheme: "kelvin_v9", segments: 1, brightnessMax: 100),
        "H6076": LedModelSpec(scheme: "h60a6", segments: 7, brightnessMax: 100),
        "H6078": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6087": LedModelSpec(scheme: "h60a6", segments: 4, brightnessMax: 100),
        "H6088": LedModelSpec(scheme: "h60a6", segments: 6, brightnessMax: 100),
        "H608A": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H608B": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H608C": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H608D": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H6097": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "H6098": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "H6099": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "H60A1": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "H60A4": LedModelSpec(scheme: "h60a6", segments: 11, brightnessMax: 100),
        "H60A6": LedModelSpec(scheme: "h60a6", segments: 13, brightnessMax: 100),
        "H60B1": LedModelSpec(scheme: "h60a6", segments: 3, brightnessMax: 100),
        "H6104": LedModelSpec(scheme: "legacy_02", segments: 0, brightnessMax: 255),
        "H6105": LedModelSpec(scheme: "legacy_02", segments: 0, brightnessMax: 254, brightnessMin: 20),
        "H6107": LedModelSpec(scheme: "legacy_02", segments: 0, brightnessMax: 254, brightnessMin: 20),
        "H6109": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H610B": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "H6110": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6113": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6114": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6118": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 254, brightnessMin: 20),
        "H611A": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H6121": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 254, brightnessMin: 20),
        "H6127": LedModelSpec(scheme: "legacy_02", segments: 0, brightnessMax: 255),
        "H6129": LedModelSpec(scheme: "legacy_02", segments: 0, brightnessMax: 254, brightnessMin: 20),
        "H6138": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6139": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H613G": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 254, brightnessMin: 20),
        "H6141": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 254, brightnessMin: 6),
        "H6142": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 254, brightnessMin: 6),
        "H6143": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H6144": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H6145": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H6146": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H6147": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H6148": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 254, brightnessMin: 20),
        "H614B": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H614E": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6154": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 254, brightnessMin: 6),
        "H6159": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H615A": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H615B": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H615C": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H615D": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H615E": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6160": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6165": LedModelSpec(scheme: "legacy_02", segments: 0, brightnessMax: 254, brightnessMin: 20),
        "H6166": LedModelSpec(scheme: "legacy_02", segments: 0, brightnessMax: 254, brightnessMin: 20),
        "H6167": LedModelSpec(scheme: "h60a6", segments: 12, brightnessMax: 100),
        "H6168": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H6169": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H616B": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H616C": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H616D": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H616E": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H6170": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 254, brightnessMin: 20),
        "H6172": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H6173": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H6175": LedModelSpec(scheme: "h60a6", segments: 10, brightnessMax: 100),
        "H6176": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H6178": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6179": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H617A": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H617C": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H617E": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H617F": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H617G": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H6181": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6182": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6185": LedModelSpec(scheme: "legacy_02", segments: 0, brightnessMax: 254, brightnessMin: 20),
        "H6188": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 254, brightnessMin: 20),
        "H618A": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H618C": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H618E": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H618F": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H618G": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H6192": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6194": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 254, brightnessMin: 20),
        "H6195": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 254, brightnessMin: 6),
        "H6196": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 254, brightnessMin: 6),
        "H6198": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H6199": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H619A": LedModelSpec(scheme: "h60a6", segments: 10, brightnessMax: 100),
        "H619B": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H619C": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H619D": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H619E": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H619Z": LedModelSpec(scheme: "h60a6", segments: 12, brightnessMax: 100),
        "H61A0": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H61A1": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H61A2": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H61A3": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H61A5": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H61A8": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H61A9": LedModelSpec(scheme: "h60a6", segments: 18, brightnessMax: 100),
        "H61B0": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H61B1": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H61B2": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H61B3": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H61B5": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H61B6": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H61B8": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H61B9": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H61BA": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H61BC": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H61BE": LedModelSpec(scheme: "h60a6", segments: 20, brightnessMax: 100),
        "H61C2": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H61C3": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H61C5": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H61D2": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "H61D3": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "H61D4": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "H61D5": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "H61D6": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "H61E0": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H61E1": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H61E5": LedModelSpec(scheme: "h60a6", segments: 12, brightnessMax: 100),
        "H61E6": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H61F2": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H61F5": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H61F6": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H6350": LedModelSpec(scheme: "h60a6", segments: 1, brightnessMax: 100),
        "H6351": LedModelSpec(scheme: "h60a6", segments: 1, brightnessMax: 100),
        "H6602": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "H6604": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "H6609": LedModelSpec(scheme: "h60a6", segments: 18, brightnessMax: 100),
        "H6630": LedModelSpec(scheme: "h60a6", segments: 0, brightnessMax: 100),
        "H6631": LedModelSpec(scheme: "h60a6", segments: 0, brightnessMax: 100),
        "H6640": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "H6641": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "H6671": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "H6672": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "H6690": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "H66A0": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "H66A1": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "H6800": LedModelSpec(scheme: "h6006", segments: 1, brightnessMax: 100),
        "H6810": LedModelSpec(scheme: "h6006", segments: 1, brightnessMax: 100),
        "H6811": LedModelSpec(scheme: "h6006", segments: 1, brightnessMax: 100),
        "H6840": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6841": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6842": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6843": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H6850": LedModelSpec(scheme: "h60a6", segments: 4, brightnessMax: 100),
        "H6860": LedModelSpec(scheme: "h60a6", segments: 10, brightnessMax: 100),
        "H6861": LedModelSpec(scheme: "h60a6", segments: 10, brightnessMax: 100),
        "H6870": LedModelSpec(scheme: "h60a6", segments: 10, brightnessMax: 100),
        "H6871": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H7004": LedModelSpec(scheme: "h60a6", segments: 0, brightnessMax: 100),
        "H7015": LedModelSpec(scheme: "h60a6", segments: 30, brightnessMax: 100),
        "H7016": LedModelSpec(scheme: "h60a6", segments: 30, brightnessMax: 100),
        "H7017": LedModelSpec(scheme: "h60a6", segments: 0, brightnessMax: 254, brightnessMin: 20),
        "H7020": LedModelSpec(scheme: "h60a6", segments: 30, brightnessMax: 100),
        "H7021": LedModelSpec(scheme: "h60a6", segments: 30, brightnessMax: 100),
        "H7025": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H7026": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H7027": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H7028": LedModelSpec(scheme: "h60a6", segments: 30, brightnessMax: 100),
        "H7029": LedModelSpec(scheme: "h60a6", segments: 24, brightnessMax: 100),
        "H702A": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H702B": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H702C": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H7033": LedModelSpec(scheme: "h60a6", segments: 30, brightnessMax: 100),
        "H703A": LedModelSpec(scheme: "h60a6", segments: 1, brightnessMax: 100),
        "H703B": LedModelSpec(scheme: "h60a6", segments: 1, brightnessMax: 100),
        "H7040": LedModelSpec(scheme: "h6006", segments: 1, brightnessMax: 100),
        "H7041": LedModelSpec(scheme: "h60a6", segments: 50, brightnessMax: 100),
        "H7042": LedModelSpec(scheme: "h60a6", segments: 50, brightnessMax: 100),
        "H7045": LedModelSpec(scheme: "h60a6", segments: 10, brightnessMax: 100),
        "H7046": LedModelSpec(scheme: "h60a6", segments: 20, brightnessMax: 100),
        "H7050": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H7051": LedModelSpec(scheme: "h60a6", segments: 24, brightnessMax: 100),
        "H7052": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H7053": LedModelSpec(scheme: "h60a6", segments: 30, brightnessMax: 100),
        "H7055": LedModelSpec(scheme: "h60a6", segments: 4, brightnessMax: 100),
        "H7056": LedModelSpec(scheme: "h60a6", segments: 8, brightnessMax: 100),
        "H7057": LedModelSpec(scheme: "h60a6", segments: 4, brightnessMax: 100),
        "H7058": LedModelSpec(scheme: "h60a6", segments: 6, brightnessMax: 100),
        "H705A": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H705B": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H705C": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H705D": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H705E": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H705F": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H7060": LedModelSpec(scheme: "h60a6", segments: 4, brightnessMax: 100),
        "H7061": LedModelSpec(scheme: "h60a6", segments: 2, brightnessMax: 100),
        "H7062": LedModelSpec(scheme: "h60a6", segments: 6, brightnessMax: 100),
        "H7063": LedModelSpec(scheme: "h60a6", segments: 3, brightnessMax: 100),
        "H7065": LedModelSpec(scheme: "h60a6", segments: 2, brightnessMax: 100),
        "H7066": LedModelSpec(scheme: "h60a6", segments: 4, brightnessMax: 100),
        "H7067": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H7068": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H7069": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H706A": LedModelSpec(scheme: "h60a6", segments: 12, brightnessMax: 100),
        "H706B": LedModelSpec(scheme: "h60a6", segments: 12, brightnessMax: 100),
        "H706C": LedModelSpec(scheme: "h60a6", segments: 12, brightnessMax: 100),
        "H7070": LedModelSpec(scheme: "h60a6", segments: 0, brightnessMax: 100),
        "H7071": LedModelSpec(scheme: "h60a6", segments: 0, brightnessMax: 100),
        "H7072": LedModelSpec(scheme: "h60a6", segments: 6, brightnessMax: 100),
        "H7073": LedModelSpec(scheme: "h60a6", segments: 0, brightnessMax: 100),
        "H7075": LedModelSpec(scheme: "h60a6", segments: 3, brightnessMax: 100),
        "H7076": LedModelSpec(scheme: "h60a6", segments: 4, brightnessMax: 100),
        "H7078": LedModelSpec(scheme: "h60a6", segments: 4, brightnessMax: 100),
        "H707A": LedModelSpec(scheme: "h60a6", segments: 6, brightnessMax: 100),
        "H707B": LedModelSpec(scheme: "h60a6", segments: 9, brightnessMax: 100),
        "H707C": LedModelSpec(scheme: "h60a6", segments: 12, brightnessMax: 100),
        "H7084": LedModelSpec(scheme: "h60a6", segments: 10, brightnessMax: 100),
        "H7086": LedModelSpec(scheme: "h60a6", segments: 4, brightnessMax: 100),
        "H7087": LedModelSpec(scheme: "h60a6", segments: 3, brightnessMax: 100),
        "H7090": LedModelSpec(scheme: "h60a6", segments: 6, brightnessMax: 100),
        "H7092": LedModelSpec(scheme: "h60a6", segments: 8, brightnessMax: 100),
        "H7093": LedModelSpec(scheme: "h60a6", segments: 2, brightnessMax: 100),
        "H7094": LedModelSpec(scheme: "h60a6", segments: 4, brightnessMax: 100),
        "H70A1": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H70A2": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H70A3": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H70B1": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H70B2": LedModelSpec(scheme: "h60a6", segments: 0, brightnessMax: 100),
        "H70B3": LedModelSpec(scheme: "h6006", segments: 1, brightnessMax: 100),
        "H70B4": LedModelSpec(scheme: "h6006", segments: 1, brightnessMax: 100),
        "H70B5": LedModelSpec(scheme: "h6006", segments: 1, brightnessMax: 100),
        "H70B6": LedModelSpec(scheme: "h6006", segments: 1, brightnessMax: 100),
        "H70B8": LedModelSpec(scheme: "h6006", segments: 1, brightnessMax: 100),
        "H70BC": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H70C1": LedModelSpec(scheme: "h60a6", segments: 10, brightnessMax: 100),
        "H70C2": LedModelSpec(scheme: "h60a6", segments: 10, brightnessMax: 100),
        "H70C4": LedModelSpec(scheme: "h60a6", segments: 10, brightnessMax: 100),
        "H70C5": LedModelSpec(scheme: "h60a6", segments: 10, brightnessMax: 100),
        "H70C7": LedModelSpec(scheme: "h60a6", segments: 10, brightnessMax: 100),
        "H70C9": LedModelSpec(scheme: "h60a6", segments: 20, brightnessMax: 100),
        "H70CB": LedModelSpec(scheme: "h60a6", segments: 10, brightnessMax: 100),
        "H70D1": LedModelSpec(scheme: "h60a6", segments: 10, brightnessMax: 100),
        "H70D2": LedModelSpec(scheme: "h60a6", segments: 10, brightnessMax: 100),
        "H70D3": LedModelSpec(scheme: "h60a6", segments: 10, brightnessMax: 100),
        "H7310": LedModelSpec(scheme: "legacy_02", segments: 0, brightnessMax: 254, brightnessMin: 20),
        "H7312": LedModelSpec(scheme: "legacy_02", segments: 0, brightnessMax: 254, brightnessMin: 20),
        "H7317": LedModelSpec(scheme: "legacy_02", segments: 0, brightnessMax: 254, brightnessMin: 20),
        "H7318": LedModelSpec(scheme: "legacy_02", segments: 0, brightnessMax: 254, brightnessMin: 20),
        "H800B": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H8015": LedModelSpec(scheme: "h6188", segments: 0, brightnessMax: 100),
        "H801A": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H801B": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H801C": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H801D": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H8022": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H8025": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H8026": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H802A": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H8057": LedModelSpec(scheme: "h60a6", segments: 4, brightnessMax: 100),
        "H805A": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H805B": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H805C": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H805D": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H8066": LedModelSpec(scheme: "h60a6", segments: 4, brightnessMax: 100),
        "H8067": LedModelSpec(scheme: "h60a6", segments: 6, brightnessMax: 100),
        "H8069": LedModelSpec(scheme: "h6006", segments: 1, brightnessMax: 100),
        "H806A": LedModelSpec(scheme: "h60a6", segments: 12, brightnessMax: 100),
        "H806C": LedModelSpec(scheme: "h60a6", segments: 12, brightnessMax: 100),
        "H8076": LedModelSpec(scheme: "h60a6", segments: 7, brightnessMax: 100),
        "H808A": LedModelSpec(scheme: "h60a6", segments: 56, brightnessMax: 100),
        "H8098": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "H80A1": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "H80A4": LedModelSpec(scheme: "h60a6", segments: 11, brightnessMax: 100),
        "H80B5": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "H80C4": LedModelSpec(scheme: "h60a6", segments: 10, brightnessMax: 100),
        "H80C5": LedModelSpec(scheme: "h60a6", segments: 10, brightnessMax: 100),
        "H80D1": LedModelSpec(scheme: "h60a6", segments: 10, brightnessMax: 100),
        "H8604": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "H8630": LedModelSpec(scheme: "h60a6", segments: 0, brightnessMax: 100),
        "H8811": LedModelSpec(scheme: "h6006", segments: 1, brightnessMax: 100),
        "H8840": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "H8841": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "R1401": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "R14A1": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "R14B1": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "R14C0": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "R14C1": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "R14C2": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "R1501": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "R1630": LedModelSpec(scheme: "h60a6", segments: 1, brightnessMax: 100),
        "R16D0": LedModelSpec(scheme: "h60a6", segments: 7, brightnessMax: 100),
        "R1741": LedModelSpec(scheme: "h60a6", segments: 8, brightnessMax: 100),
        "R2A80": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "R2A81": LedModelSpec(scheme: "h60a6", segments: 14, brightnessMax: 100),
        "R617G": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "R618D": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "R6842": LedModelSpec(scheme: "h6006", segments: 0, brightnessMax: 100),
        "R6860": LedModelSpec(scheme: "h60a6", segments: 10, brightnessMax: 100),
        "R6861": LedModelSpec(scheme: "h60a6", segments: 10, brightnessMax: 100),
        "R6871": LedModelSpec(scheme: "h60a6", segments: 15, brightnessMax: 100),
        "R707A": LedModelSpec(scheme: "h60a6", segments: 6, brightnessMax: 100),
        "R707B": LedModelSpec(scheme: "h60a6", segments: 9, brightnessMax: 100),
        "R707C": LedModelSpec(scheme: "h60a6", segments: 12, brightnessMax: 100)
    ]

    static let melkPrefixes = [
        "MELK", "ELBU", "SHY-LAMPL", "BYC-", "SXY-", "GLX-", "HELK", "THUNDEROBOT"
    ]

    static let lotusPrefixes = [
        "ELK-", "ELK~", "ELK_",
        "LED LIGHT STRIP", "LED CONSTELLATION", "CS-FANLED",
        "MHRS-", "YD-BLEDW", "OY-RGBW", "EL#",
        "JACKYLED", "KS03", "BLEDOM", "HILIGHT", "DUOCO", "LOTUS",
        "HX6-", "HCW-", "JSY-BT5V", "AZUMI", "MERKURY"
    ]

    static let trionesPrefixes = [
        "TRIONES", "LEDBLUE", "LEDBLE", "DREAM~", "QHM-", "LEDNET",
        "HAPPYLIGHTING", "ZENGGE", "SURPLIFE", "MAGICHUE", "LED_DMX", "DMX-",
        "IDL-", "ISP-", "IDEAL"
    ]

    static let spSeriesPrefixes = ["SP110E", "SP105E", "SP107E", "SP108E"]
    static let banlanxPrefixes = [
        "SP611E", "SP617E", "SP620E", "SP621E", "SP511E",
        "SP601E", "SP602E", "SP608E", "SP630E", "BANLANX"
    ]

    static func extractSku(name: String) -> String? {
        let up = name.uppercased()
        if up.contains("PLAYBULB") { return "PLAYBULB" }
        if let match = banlanxPrefixes.first(where: { up.contains($0) }) { return match }
        if let match = spSeriesPrefixes.first(where: { up.contains($0) }) { return match }
        if trionesPrefixes.contains(where: { up.hasPrefix($0) || up.contains($0) }) {
            let parts = up.components(separatedBy: CharacterSet(charactersIn: ":-~_"))
            if let first = parts.first, !first.isEmpty {
                return String(first.prefix(14))
            }
            return "Triones"
        }
        if up.contains("BJ_LED") || up.contains("MOHUAN") {
            if up.contains("BJ_LED_MHC") { return "BJ_LED_MHC" }
            if up.contains("BJ_LED_HC") { return "BJ_LED_HC" }
            if up.contains("BJ_LED_M") { return "BJ_LED_M" }
            if up.contains("MOHUAN") { return "MOHUAN" }
            return "BJ_LED"
        }
        if melkPrefixes.contains(where: { up.hasPrefix($0) || up.contains($0) }) {
            let parts = up.components(separatedBy: CharacterSet(charactersIn: "_ "))
            if let first = parts.first, !first.isEmpty {
                return String(first.prefix(14))
            }
            return "MELK"
        }
        if lotusPrefixes.contains(where: { up.hasPrefix($0) || up.contains($0) }) {
            let parts = up.components(separatedBy: CharacterSet(charactersIn: "_ ~"))
            if let first = parts.first, !first.isEmpty {
                return String(first.prefix(14))
            }
            return "ELK-LED"
        }
        if let regex = try? NSRegularExpression(pattern: "(?:^|[^A-Z0-9])([BHR][0-9][0-9A-Z]{2,4})(?=$|[^A-Z0-9])"),
           let match = regex.firstMatch(in: up, range: NSRange(up.startIndex..., in: up)),
           let range = Range(match.range(at: 1), in: up) {
            return String(up[range])
        }
        return nil
    }

    static func specFor(name: String) -> LedModelSpec {
        let up = name.uppercased()
        if up.contains("PLAYBULB") {
            return LedModelSpec(scheme: "playbulb", segments: 1, brightnessMax: 100)
        }
        if up.contains("SP601E") { return LedModelSpec(scheme: "banlanx601", segments: 1, brightnessMax: 255) }
        if up.contains("SP602E") || up.contains("SP608E") { return LedModelSpec(scheme: "banlanx60x", segments: 1, brightnessMax: 255) }
        if up.contains("SP630E") { return LedModelSpec(scheme: "banlanx630", segments: 1, brightnessMax: 255) }
        if banlanxPrefixes.contains(where: { up.contains($0) }) {
            return LedModelSpec(scheme: "banlanx", segments: 1, brightnessMax: 255)
        }
        if spSeriesPrefixes.contains(where: { up.contains($0) }) {
            return LedModelSpec(scheme: "sp110e", segments: 1, brightnessMax: 255)
        }
        if trionesPrefixes.contains(where: { up.hasPrefix($0) || up.contains($0) }) {
            return LedModelSpec(scheme: "triones", segments: 1, brightnessMax: 100)
        }
        if up.contains("BJ_LED") || up.contains("MOHUAN") {
            let isM = up.contains("BJ_LED_M") || up.contains("MOHUAN")
            return LedModelSpec(scheme: isM ? "mohuan_m" : "mohuan", segments: 1, brightnessMax: 100)
        }
        if melkPrefixes.contains(where: { up.hasPrefix($0) || up.contains($0) }) {
            return LedModelSpec(scheme: "melk", segments: 1, brightnessMax: 100)
        }
        if lotusPrefixes.contains(where: { up.hasPrefix($0) || up.contains($0) }) {
            let isWct = up.contains("WCT") || up.contains("WCB") || up.contains("CARCW")
            return LedModelSpec(scheme: isWct ? "lotus_wct" : "lotus", segments: 1, brightnessMax: 100)
        }
        if let sku = extractSku(name: name), let spec = specs[sku] {
            return spec
        }
        let low = name.lowercased()
        if low.contains("h70") || low.contains("h61a") || low.contains("h61e") || low.contains("h60a") {
            return LedModelSpec(scheme: "h60a6", segments: 10, brightnessMax: 100)
        }
        return LedModelSpec(scheme: "legacy_02", segments: 0, brightnessMax: 255)
    }
}
