
import customtkinter as ctk
from tkinter import messagebox


# ---------------------------------------------------------
# SEEKFLOW THEME
# ---------------------------------------------------------
BG = "#F4F1EA"
PANEL = "#FFFFFF"
TEAL = "#13A4B5"
TEAL_DARK = "#078FA3"
NAVY = "#1710A8"
BLUE = "#0753B7"
PALE = "#D9F6FA"
TEXT = "#334155"
MUTED = "#64748B"
BORDER = "#E2E8F0"
SOFT_TEAL = "#E8F8FA"


class SeekFlowUI(ctk.CTk):

    def __init__(self, run_callback):
        super().__init__()

        self.run_callback = run_callback
        self.results = {}
        self.active_algorithm = "FCFS"

        self.title("SeekFlow - Disk Scheduling Algorithm Simulator")
        self.geometry("1100x820")
        self.minsize(880, 650)
        self.configure(fg_color=BG)

        self.main_container = ctk.CTkScrollableFrame(
            self,
            fg_color=BG,
            corner_radius=0
        )
        self.main_container.pack(fill="both", expand=True)

        self.create_header()
        self.create_dashboard()
        self.create_configuration()
        self.create_results()

    # -----------------------------------------------------
    # HEADER
    # -----------------------------------------------------
    def create_header(self):

        header = ctk.CTkFrame(
            self.main_container,
            fg_color=TEAL,
            corner_radius=22,
            height=145
        )
        header.pack(fill="x", padx=26, pady=(22, 14))
        header.pack_propagate(False)

        title_frame = ctk.CTkFrame(
            header,
            fg_color="transparent"
        )
        title_frame.pack(anchor="w", padx=27, pady=(17, 0))

        ctk.CTkLabel(
            title_frame,
            text="Seek",
            font=("Arial", 46, "bold"),
            text_color="#FFFFFF"
        ).pack(side="left")

        ctk.CTkLabel(
            title_frame,
            text="Flow",
            font=("Arial", 46, "bold"),
            text_color=NAVY
        ).pack(side="left")

        ctk.CTkLabel(
            header,
            text="DISK SCHEDULING ALGORITHM SIMULATOR",
            font=("Arial", 15, "bold"),
            text_color="#FFFFFF"
        ).pack(anchor="w", padx=31)

        ctk.CTkLabel(
            header,
            text="Visualize. Simulate. Compare.",
            font=("Arial", 12),
            text_color="#E8FAFC"
        ).pack(anchor="w", padx=31, pady=(3, 0))

    # -----------------------------------------------------
    # DASHBOARD CARDS
    # -----------------------------------------------------
    def create_dashboard(self):

        dashboard = ctk.CTkFrame(
            self.main_container,
            fg_color="transparent"
        )
        dashboard.pack(fill="x", padx=26, pady=7)

        dashboard.grid_columnconfigure((0, 1), weight=1)

        self.head_value = self.create_summary_card(
            dashboard,
            "◉",
            "INITIAL HEAD",
            "Starting cylinder position",
            "0",
            0
        )

        self.request_value = self.create_summary_card(
            dashboard,
            "≡",
            "REQUESTS",
            "Total disk requests",
            "0",
            1
        )

    def create_summary_card(
        self, parent, icon, title, subtitle, value, column
    ):

        card = ctk.CTkFrame(
            parent,
            fg_color=PANEL,
            corner_radius=18,
            border_width=1,
            border_color=BORDER
        )
        card.grid(
            row=0,
            column=column,
            sticky="ew",
            padx=7,
            pady=6
        )

        card.grid_columnconfigure(1, weight=1)

        ctk.CTkLabel(
            card,
            text=icon,
            font=("Arial", 25, "bold"),
            text_color=TEAL,
            fg_color=SOFT_TEAL,
            corner_radius=13,
            width=54,
            height=54
        ).grid(
            row=0,
            column=0,
            rowspan=2,
            padx=(17, 13),
            pady=17
        )

        ctk.CTkLabel(
            card,
            text=title,
            font=("Arial", 15, "bold"),
            text_color=NAVY
        ).grid(
            row=0,
            column=1,
            sticky="sw",
            pady=(18, 0)
        )

        ctk.CTkLabel(
            card,
            text=subtitle,
            font=("Arial", 11),
            text_color=MUTED
        ).grid(
            row=1,
            column=1,
            sticky="nw",
            pady=(2, 17)
        )

        value_label = ctk.CTkLabel(
            card,
            text=value,
            font=("Arial", 29, "bold"),
            text_color=BLUE,
            fg_color=PALE,
            corner_radius=14,
            width=88,
            height=66
        )

        value_label.grid(
            row=0,
            column=2,
            rowspan=2,
            padx=17,
            pady=13
        )

        return value_label

    # -----------------------------------------------------
    # DISK CONFIGURATION
    # -----------------------------------------------------
    def create_configuration(self):

        panel = ctk.CTkFrame(
            self.main_container,
            fg_color=PANEL,
            corner_radius=20,
            border_width=1,
            border_color=BORDER
        )
        panel.pack(fill="x", padx=26, pady=12)

        heading = ctk.CTkFrame(
            panel,
            fg_color="transparent"
        )
        heading.pack(fill="x", padx=21, pady=(17, 7))

        ctk.CTkLabel(
            heading,
            text="01",
            font=("Arial", 12, "bold"),
            text_color="#FFFFFF",
            fg_color=TEAL,
            corner_radius=8,
            width=31,
            height=27
        ).pack(side="left", padx=(0, 10))

        ctk.CTkLabel(
            heading,
            text="DISK CONFIGURATION",
            font=("Arial", 18, "bold"),
            text_color=TEAL_DARK
        ).pack(side="left")

        fields = ctk.CTkFrame(
            panel,
            fg_color="transparent"
        )
        fields.pack(fill="x", padx=15)

        fields.grid_columnconfigure(
            (0, 1, 2),
            weight=1
        )

        self.head_entry = self.create_input(
            fields,
            "Initial Head Position",
            "50",
            0,
            0
        )

        self.min_entry = self.create_input(
            fields,
            "Minimum Cylinder",
            "0",
            0,
            1
        )

        self.max_entry = self.create_input(
            fields,
            "Maximum Cylinder",
            "199",
            0,
            2
        )

        self.queue_entry = self.create_input(
            fields,
            "Request Queue (comma separated)",
            "82, 170, 43, 140, 24, 16, 190",
            1,
            0,
            columnspan=2
        )

        direction_frame = ctk.CTkFrame(
            fields,
            fg_color="#F8FAFC",
            corner_radius=12,
            border_width=1,
            border_color=BORDER
        )

        direction_frame.grid(
            row=1,
            column=2,
            sticky="ew",
            padx=8,
            pady=8
        )

        ctk.CTkLabel(
            direction_frame,
            text="SCAN Direction",
            font=("Arial", 13, "bold"),
            text_color=TEXT
        ).pack(
            anchor="w",
            padx=13,
            pady=(10, 5)
        )

        self.direction = ctk.StringVar(value="Higher")

        radio_row = ctk.CTkFrame(
            direction_frame,
            fg_color="transparent"
        )
        radio_row.pack(
            anchor="w",
            padx=9,
            pady=(0, 10)
        )

        ctk.CTkRadioButton(
            radio_row,
            text="Higher",
            variable=self.direction,
            value="Higher",
            fg_color=TEAL,
            hover_color=TEAL_DARK,
            text_color=TEXT,
            font=("Arial", 12)
        ).pack(side="left", padx=5)

        ctk.CTkRadioButton(
            radio_row,
            text="Lower",
            variable=self.direction,
            value="Lower",
            fg_color=TEAL,
            hover_color=TEAL_DARK,
            text_color=TEXT,
            font=("Arial", 12)
        ).pack(side="left", padx=10)

        ctk.CTkButton(
            panel,
            text="RUN ALL SIMULATIONS",
            height=49,
            corner_radius=13,
            fg_color=TEAL,
            hover_color=TEAL_DARK,
            text_color="#FFFFFF",
            font=("Arial", 15, "bold"),
            command=self.run_simulation
        ).pack(
            fill="x",
            padx=21,
            pady=(10, 19)
        )

    def create_input(
        self, parent, label, default, row, column, columnspan=1
    ):

        frame = ctk.CTkFrame(
            parent,
            fg_color="transparent"
        )

        frame.grid(
            row=row,
            column=column,
            columnspan=columnspan,
            sticky="ew",
            padx=8,
            pady=8
        )

        ctk.CTkLabel(
            frame,
            text=label,
            font=("Arial", 13, "bold"),
            text_color=TEXT
        ).pack(
            anchor="w",
            pady=(0, 6)
        )

        entry = ctk.CTkEntry(
            frame,
            height=44,
            corner_radius=11,
            font=("Arial", 14),
            fg_color="#FFFFFF",
            text_color=TEXT,
            border_color="#CBD5E1",
            border_width=1,
            placeholder_text="Enter value..."
        )

        entry.pack(fill="x")
        entry.insert(0, default)

        return entry

    # -----------------------------------------------------
    # RESULTS SECTION
    # -----------------------------------------------------
    def create_results(self):

        self.results_panel = ctk.CTkFrame(
            self.main_container,
            fg_color=PANEL,
            corner_radius=20,
            border_width=1,
            border_color=BORDER
        )

        self.results_panel.pack(
            fill="both",
            expand=True,
            padx=26,
            pady=(2, 20)
        )

        heading = ctk.CTkFrame(
            self.results_panel,
            fg_color="transparent"
        )
        heading.pack(
            fill="x",
            padx=21,
            pady=(17, 8)
        )

        ctk.CTkLabel(
            heading,
            text="02",
            font=("Arial", 12, "bold"),
            text_color="#FFFFFF",
            fg_color=TEAL,
            corner_radius=8,
            width=31,
            height=27
        ).pack(side="left", padx=(0, 10))

        ctk.CTkLabel(
            heading,
            text="RESULTS OVERVIEW",
            font=("Arial", 18, "bold"),
            text_color=TEAL_DARK
        ).pack(side="left")

        # RESULT CARDS
        cards = ctk.CTkFrame(
            self.results_panel,
            fg_color="transparent"
        )
        cards.pack(fill="x", padx=14)

        cards.grid_columnconfigure(
            (0, 1, 2),
            weight=1
        )

        self.result_values = {}

        descriptions = {
            "FCFS": "First Come First Serve",
            "SSTF": "Shortest Seek Time First",
            "SCAN": "Elevator Algorithm"
        }

        for column, name in enumerate(["FCFS", "SSTF", "SCAN"]):

            card = ctk.CTkFrame(
                cards,
                fg_color="#F8FAFC",
                corner_radius=15,
                border_width=1,
                border_color=BORDER
            )

            card.grid(
                row=0,
                column=column,
                sticky="ew",
                padx=7,
                pady=5
            )

            ctk.CTkLabel(
                card,
                text=name,
                font=("Arial", 17, "bold"),
                text_color=BLUE
            ).pack(pady=(13, 1))

            ctk.CTkLabel(
                card,
                text=descriptions[name],
                font=("Arial", 10),
                text_color=MUTED
            ).pack()

            value = ctk.CTkLabel(
                card,
                text="--",
                font=("Arial", 31, "bold"),
                text_color=TEAL_DARK
            )
            value.pack(pady=(5, 0))

            ctk.CTkLabel(
                card,
                text="total head movement",
                font=("Arial", 10),
                text_color=MUTED
            ).pack(pady=(0, 13))

            self.result_values[name] = value

        # DETAILED RESULTS TITLE
        ctk.CTkLabel(
            self.results_panel,
            text="DETAILED RESULTS",
            font=("Arial", 16, "bold"),
            text_color=TEAL_DARK
        ).pack(
            anchor="w",
            padx=21,
            pady=(17, 7)
        )

        # ALGORITHM TABS
        self.tabs = ctk.CTkFrame(
            self.results_panel,
            fg_color="transparent"
        )
        self.tabs.pack(anchor="w", padx=19)

        self.tab_buttons = {}

        for name in ["FCFS", "SCAN", "SSTF"]:

            button = ctk.CTkButton(
                self.tabs,
                text=name,
                width=95,
                height=34,
                corner_radius=10,
                fg_color=TEAL if name == "FCFS" else "#FFFFFF",
                text_color="#FFFFFF" if name == "FCFS" else BLUE,
                hover_color=TEAL_DARK,
                border_width=1,
                border_color=TEAL,
                font=("Arial", 12, "bold"),
                command=lambda n=name: self.show_results(n)
            )

            button.pack(side="left", padx=3)
            self.tab_buttons[name] = button

        # UPDATED RESPONSIVE TABLE
        self.table = ctk.CTkScrollableFrame(
            self.results_panel,
            fg_color="#FFFFFF",
            corner_radius=12,
            border_width=1,
            border_color=BORDER,
            height=230
        )

        self.table.pack(
            fill="x",
            expand=True,
            padx=20,
            pady=9
        )

        # DISKTRAIL SECTION
        trail_heading = ctk.CTkFrame(
            self.results_panel,
            fg_color="transparent"
        )
        trail_heading.pack(
            fill="x",
            padx=21,
            pady=(10, 5)
        )

        ctk.CTkLabel(
            trail_heading,
            text="DISKTRAIL",
            font=("Arial", 16, "bold"),
            text_color=TEAL_DARK
        ).pack(side="left")

        ctk.CTkLabel(
            trail_heading,
            text="HEAD MOVEMENT PATH",
            font=("Arial", 11),
            text_color=MUTED
        ).pack(side="left", padx=9)

        self.disktrail_info = ctk.CTkLabel(
            self.results_panel,
            text="Run a simulation to visualize the disk head movement.",
            font=("Arial", 11),
            text_color=MUTED
        )

        self.disktrail_info.pack(
            anchor="w",
            padx=22,
            pady=(0, 7)
        )

        self.disktrail_frame = ctk.CTkScrollableFrame(
            self.results_panel,
            orientation="horizontal",
            fg_color="#F8FAFC",
            corner_radius=14,
            border_width=1,
            border_color=BORDER,
            height=112
        )

        self.disktrail_frame.pack(
            fill="x",
            padx=20,
            pady=(0, 17)
        )

        self.render_disktrail_placeholder()
        self.show_empty_table()

    # -----------------------------------------------------
    # INPUT VALIDATION
    # -----------------------------------------------------
    def validate_inputs(self):

        head_text = self.head_entry.get().strip()

        if not head_text:
            messagebox.showwarning(
                "Missing Input",
                "Please enter the Initial Head Position."
            )
            self.head_entry.focus()
            return None

        try:
            head = int(head_text)
        except ValueError:
            messagebox.showwarning(
                "Invalid Input",
                "Initial Head Position must be a whole number."
            )
            self.head_entry.focus()
            return None

        min_text = self.min_entry.get().strip()

        if not min_text:
            messagebox.showwarning(
                "Missing Input",
                "Please enter the Minimum Cylinder."
            )
            self.min_entry.focus()
            return None

        try:
            minimum = int(min_text)
        except ValueError:
            messagebox.showwarning(
                "Invalid Input",
                "Minimum Cylinder must be a whole number."
            )
            self.min_entry.focus()
            return None

        max_text = self.max_entry.get().strip()

        if not max_text:
            messagebox.showwarning(
                "Missing Input",
                "Please enter the Maximum Cylinder."
            )
            self.max_entry.focus()
            return None

        try:
            maximum = int(max_text)
        except ValueError:
            messagebox.showwarning(
                "Invalid Input",
                "Maximum Cylinder must be a whole number."
            )
            self.max_entry.focus()
            return None

        if minimum >= maximum:
            messagebox.showwarning(
                "Invalid Disk Range",
                "Minimum Cylinder must be lower than Maximum Cylinder."
            )
            self.min_entry.focus()
            return None

        if not minimum <= head <= maximum:
            messagebox.showwarning(
                "Out of Range",
                f"Initial Head Position must be between "
                f"{minimum} and {maximum}."
            )
            self.head_entry.focus()
            return None

        queue_text = self.queue_entry.get().strip()

        if not queue_text:
            messagebox.showwarning(
                "Missing Input",
                "Please enter at least one disk request."
            )
            self.queue_entry.focus()
            return None

        request_items = queue_text.split(",")

        if any(not item.strip() for item in request_items):
            messagebox.showwarning(
                "Invalid Request Queue",
                "Remove empty values or extra commas from the request queue."
            )
            self.queue_entry.focus()
            return None

        requests = []

        for item in request_items:
            try:
                requests.append(int(item.strip()))
            except ValueError:
                messagebox.showwarning(
                    "Invalid Request Queue",
                    f"'{item.strip()}' is not a valid cylinder number. "
                    "Enter whole numbers separated by commas."
                )
                self.queue_entry.focus()
                return None

        for request in requests:

            if not minimum <= request <= maximum:
                messagebox.showwarning(
                    "Request Out of Range",
                    f"Cylinder {request} is outside the disk range "
                    f"({minimum} to {maximum})."
                )
                self.queue_entry.focus()
                return None

        direction = self.direction.get()

        if direction not in ["Higher", "Lower"]:
            messagebox.showwarning(
                "Missing Direction",
                "Please select Higher or Lower for the SCAN direction."
            )
            return None

        return head, requests, minimum, maximum, direction

    # -----------------------------------------------------
    # RUN ALL ALGORITHMS
    # -----------------------------------------------------
    def run_simulation(self):

        validated = self.validate_inputs()

        if validated is None:
            return

        head, requests, minimum, maximum, direction = validated

        try:

            self.results = self.run_callback(
                head,
                requests,
                minimum,
                maximum,
                direction
            )

            self.head_value.configure(text=str(head))
            self.request_value.configure(text=str(len(requests)))

            for name in ["FCFS", "SSTF", "SCAN"]:

                self.result_values[name].configure(
                    text=str(self.results[name]["total"])
                )

            self.show_results(self.active_algorithm)

        except Exception as error:

            messagebox.showerror(
                "Simulation Error",
                f"Unable to complete simulation:\n{error}"
            )

    # -----------------------------------------------------
    # DISPLAY EMPTY TABLE
    # -----------------------------------------------------
    def show_empty_table(self):

        for widget in self.table.winfo_children():
            widget.destroy()

        ctk.CTkLabel(
            self.table,
            text="Run a simulation to view detailed results.",
            text_color=MUTED,
            font=("Arial", 12)
        ).pack(pady=25)

    # -----------------------------------------------------
    # DISPLAY RESULTS - UPDATED RESPONSIVE TABLE
    # -----------------------------------------------------
    def show_results(self, algorithm):

        self.active_algorithm = algorithm

        # Update selected tab
        for name, button in self.tab_buttons.items():

            selected = name == algorithm

            button.configure(
                fg_color=TEAL if selected else "#FFFFFF",
                text_color="#FFFFFF" if selected else BLUE
            )

        if algorithm not in self.results:
            self.show_empty_table()
            self.render_disktrail_placeholder()
            return

        # Clear previous table
        for widget in self.table.winfo_children():
            widget.destroy()

        result = self.results[algorithm]
        rows = result["rows"]

        headers = [
            "STEP",
            "HEAD MOVEMENT",
            "MOVEMENT",
            "TOTAL MOVEMENT"
        ]

        # Make columns equally responsive
        for col in range(4):
            self.table.grid_columnconfigure(
                col,
                weight=1,
                uniform="columns"
            )

        # TABLE HEADERS
        for col, heading in enumerate(headers):

            ctk.CTkLabel(
                self.table,
                text=heading,
                height=38,
                fg_color=TEAL,
                text_color="#FFFFFF",
                font=("Arial", 11, "bold"),
                corner_radius=5,
                anchor="center"
            ).grid(
                row=0,
                column=col,
                padx=3,
                pady=3,
                sticky="ew"
            )

        # TABLE DATA
        for row_index, row in enumerate(rows, start=1):

            values = [
                row["step"],
                f'{row["from"]} → {row["to"]}',
                row["movement"],
                row["total"]
            ]

            row_color = (
                "#F0FAFB"
                if row_index % 2 == 0
                else "#FFFFFF"
            )

            for col, value in enumerate(values):

                ctk.CTkLabel(
                    self.table,
                    text=str(value),
                    height=36,
                    fg_color=row_color,
                    text_color=TEXT,
                    font=("Arial", 12),
                    corner_radius=4,
                    anchor="center"
                ).grid(
                    row=row_index,
                    column=col,
                    padx=3,
                    pady=2,
                    sticky="ew"
                )

        # TOTAL MOVEMENT ROW
        total_row = len(rows) + 1

        ctk.CTkLabel(
            self.table,
            text="TOTAL MOVEMENT",
            height=38,
            fg_color=PALE,
            text_color=NAVY,
            font=("Arial", 11, "bold"),
            anchor="center"
        ).grid(
            row=total_row,
            column=0,
            columnspan=3,
            padx=3,
            pady=(6, 3),
            sticky="ew"
        )

        ctk.CTkLabel(
            self.table,
            text=str(result["total"]),
            height=38,
            fg_color=PALE,
            text_color=TEAL_DARK,
            font=("Arial", 13, "bold"),
            anchor="center"
        ).grid(
            row=total_row,
            column=3,
            padx=3,
            pady=(6, 3),
            sticky="ew"
        )

        # Update DiskTrail
        sequence = result.get("sequence", [])

        self.render_disktrail(
            algorithm,
            sequence,
            result.get("total", 0)
        )

    # -----------------------------------------------------
    # DISKTRAIL PLACEHOLDER
    # -----------------------------------------------------
    def render_disktrail_placeholder(self):

        for widget in self.disktrail_frame.winfo_children():
            widget.destroy()

        ctk.CTkLabel(
            self.disktrail_frame,
            text="Your cylinder-by-cylinder path will appear here "
                 "after simulation.",
            font=("Arial", 12),
            text_color=MUTED
        ).pack(
            padx=18,
            pady=30
        )

        self.disktrail_info.configure(
            text="The path will show the starting head, each stop, "
                 "and movement direction."
        )

    # -----------------------------------------------------
    # DISKTRAIL VISUALIZATION
    # -----------------------------------------------------
    def render_disktrail(self, algorithm, sequence, total_movement):

        for widget in self.disktrail_frame.winfo_children():
            widget.destroy()

        if not sequence:
            self.render_disktrail_placeholder()
            return

        minimum = int(self.min_entry.get())
        maximum = int(self.max_entry.get())

        stop_count = len(sequence) - 1

        self.disktrail_info.configure(
            text=(
                f"{algorithm}  •  {stop_count} head movements  "
                f"•  Total movement: {total_movement} cylinders"
            )
        )

        for index, cylinder in enumerate(sequence):

            # Identify the type of stop
            is_start = index == 0

            is_scan_boundary = (
                algorithm == "SCAN"
                and not is_start
                and cylinder in (minimum, maximum)
            )

            if is_start:

                node_title = "START"
                node_color = TEAL
                number_color = "#FFFFFF"
                title_color = "#E8FAFC"

            elif is_scan_boundary:

                node_title = "BOUNDARY"
                node_color = "#EDEBFF"
                number_color = NAVY
                title_color = NAVY

            else:

                node_title = f"STEP {index}"
                node_color = PALE
                number_color = BLUE
                title_color = TEAL_DARK

            # Cylinder card
            node = ctk.CTkFrame(
                self.disktrail_frame,
                fg_color=node_color,
                corner_radius=12,
                width=86,
                height=70
            )

            node.pack(
                side="left",
                padx=(12 if index == 0 else 4, 4),
                pady=15
            )

            node.pack_propagate(False)

            ctk.CTkLabel(
                node,
                text=node_title,
                font=("Arial", 9, "bold"),
                text_color=title_color
            ).pack(pady=(8, 0))

            ctk.CTkLabel(
                node,
                text=str(cylinder),
                font=("Arial", 20, "bold"),
                text_color=number_color
            ).pack(pady=(0, 5))

            # Arrow between cylinders
            if index < len(sequence) - 1:

                ctk.CTkLabel(
                    self.disktrail_frame,
                    text="→",
                    font=("Arial", 22, "bold"),
                    text_color=TEAL_DARK
                ).pack(
                    side="left",
                    padx=2,
                    pady=15
                )

