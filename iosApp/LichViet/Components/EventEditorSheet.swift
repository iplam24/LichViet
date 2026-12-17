import SwiftUI

struct EventEditorSheet: View {
    let initialDate: SwiftSolarDate
    let existingEvent: PersonalEventModel?
    let palette: FestivePalette
    let onSave: (PersonalEventModel) -> Void
    let onDelete: ((UUID) -> Void)?

    @Environment(\.dismiss) private var dismiss
    @EnvironmentObject private var store: PersonalEventStore

    @State private var title: String
    @State private var note: String
    @State private var timeText: String
    @State private var reminderEnabled: Bool
    @State private var pickerDate: Date
    @State private var reminderLeadMinutes: Int
    @State private var errorMessage: String?

    init(
        initialDate: SwiftSolarDate,
        existingEvent: PersonalEventModel?,
        palette: FestivePalette,
        onSave: @escaping (PersonalEventModel) -> Void,
        onDelete: ((UUID) -> Void)? = nil
    ) {
        self.initialDate = initialDate
        self.existingEvent = existingEvent
        self.palette = palette
        self.onSave = onSave
        self.onDelete = onDelete

        _title = State(initialValue: existingEvent?.title ?? "")
        _note = State(initialValue: existingEvent?.note ?? "")
        _timeText = State(initialValue: existingEvent?.timeText ?? "")
        _reminderEnabled = State(initialValue: existingEvent?.reminderEnabled ?? false)
        _reminderLeadMinutes = State(initialValue: existingEvent?.reminderLeadMinutes ?? 0)

        var comps = DateComponents()
        comps.hour = existingEvent?.reminderHour ?? 8
        comps.minute = existingEvent?.reminderMinute ?? 0
        _pickerDate = State(initialValue: Calendar.current.date(from: comps) ?? Date())
    }

    var body: some View {
        NavigationStack {
            Form {
                Section("Ngày \(initialDate.formatVn())") {
                    TextField("Tiêu đề sự kiện / lịch hẹn", text: $title)
                    TextField("Giờ ghi chú (tuỳ chọn, vd 08:30)", text: $timeText)
                    TextField("Ghi chú thêm", text: $note, axis: .vertical)
                        .lineLimit(2...4)
                }

                Section("Nhắc nhở thông báo") {
                    Toggle("Bật nhắc nhở", isOn: $reminderEnabled)
                        .onChange(of: reminderEnabled) { _, newValue in
                            if newValue {
                                Task {
                                    let granted = await store.requestNotificationPermission()
                                    if !granted {
                                        reminderEnabled = false
                                    }
                                }
                            }
                        }

                    if reminderEnabled {
                        DatePicker(
                            "Giờ nhắc",
                            selection: $pickerDate,
                            displayedComponents: .hourAndMinute
                        )

                        Button("+1 phút (test nhanh)") {
                            pickerDate = Date().addingTimeInterval(60)
                        }
                        .foregroundStyle(palette.accentDark)

                        Picker("Nhắc trước", selection: $reminderLeadMinutes) {
                            Text("Đúng giờ").tag(0)
                            Text("15 phút").tag(15)
                            Text("1 giờ").tag(60)
                            Text("1 ngày").tag(1440)
                        }
                    }
                }

                if let errorMessage {
                    Section {
                        Text(errorMessage)
                            .foregroundStyle(.red)
                    }
                }

                if let existingEvent, let onDelete {
                    Section {
                        Button("Xóa sự kiện", role: .destructive) {
                            onDelete(existingEvent.id)
                            dismiss()
                        }
                    }
                }
            }
            .navigationTitle(existingEvent == nil ? "Thêm sự kiện" : "Sửa sự kiện")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .topBarLeading) {
                    Button("Hủy") { dismiss() }
                }
                ToolbarItem(placement: .topBarTrailing) {
                    Button("Lưu") {
                        let trimmed = title.trimmingCharacters(in: .whitespacesAndNewlines)
                        guard !trimmed.isEmpty else {
                            errorMessage = "Vui lòng nhập tiêu đề sự kiện."
                            return
                        }
                        let comps = Calendar.current.dateComponents([.hour, .minute], from: pickerDate)
                        let hour = comps.hour ?? 8
                        let minute = comps.minute ?? 0
                        let formatted = String(format: "%02d:%02d", hour, minute)
                        let finalTime = timeText.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty && reminderEnabled
                            ? formatted
                            : timeText.trimmingCharacters(in: .whitespacesAndNewlines)

                        let model = PersonalEventModel(
                            id: existingEvent?.id ?? UUID(),
                            title: trimmed,
                            note: note.trimmingCharacters(in: .whitespacesAndNewlines),
                            solarDate: initialDate,
                            timeText: finalTime,
                            reminderEnabled: reminderEnabled,
                            reminderHour: hour,
                            reminderMinute: minute,
                            reminderLeadMinutes: reminderLeadMinutes
                        )
                        onSave(model)
                        dismiss()
                    }
                    .fontWeight(.semibold)
                    .tint(palette.accentDark)
                }
            }
        }
    }
}
