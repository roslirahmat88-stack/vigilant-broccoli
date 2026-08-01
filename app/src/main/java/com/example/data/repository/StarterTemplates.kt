package com.example.data.repository

import com.example.data.model.ChecklistItem
import com.example.data.model.ChecklistSection
import com.example.data.model.ChecklistTemplate

object StarterTemplates {
    val iso45001Template = ChecklistTemplate(
        id = "tpl_iso_45001",
        name = "ISO 45001:2018 OH&S Management System",
        description = "Standard clause audit for Occupational Health and Safety Management Systems",
        standardOrCategory = "ISO 45001:2018",
        sections = listOf(
            ChecklistSection(
                id = "sec_iso_4",
                sectionTitle = "Clause 4: Context of the Organization",
                items = listOf(
                    ChecklistItem(
                        id = "item_4_1",
                        clauseRef = "4.1",
                        requirementText = "Has the organization determined internal and external issues relevant to its OH&S management system?",
                        guidanceNotes = "Check PESTLE/SWOT analysis, context register, or strategic review records.",
                        isMandatory = true
                    ),
                    ChecklistItem(
                        id = "item_4_2",
                        clauseRef = "4.2",
                        requirementText = "Have the needs and expectations of workers and other interested parties been identified?",
                        guidanceNotes = "Review stakeholder matrix, worker consultation logs, and legal requirements.",
                        isMandatory = true
                    )
                )
            ),
            ChecklistSection(
                id = "sec_iso_5",
                sectionTitle = "Clause 5: Leadership and Worker Participation",
                items = listOf(
                    ChecklistItem(
                        id = "item_5_1",
                        clauseRef = "5.1",
                        requirementText = "Does top management demonstrate leadership and commitment towards OH&S performance?",
                        guidanceNotes = "Verify resourcing, HSE policy awareness, and management review participation.",
                        isMandatory = true
                    ),
                    ChecklistItem(
                        id = "item_5_2",
                        clauseRef = "5.2",
                        requirementText = "Is an OH&S Policy established, maintained, and communicated across all levels?",
                        guidanceNotes = "Examine signed policy on display, worker interviews, and site inductions.",
                        isMandatory = true
                    ),
                    ChecklistItem(
                        id = "item_5_4",
                        clauseRef = "5.4",
                        requirementText = "Are processes established for consultation and participation of non-managerial workers?",
                        guidanceNotes = "Verify HSE committee minutes, toolbox talk records, and safety representative involvement.",
                        isMandatory = true
                    )
                )
            ),
            ChecklistSection(
                id = "sec_iso_6",
                sectionTitle = "Clause 6: Planning",
                items = listOf(
                    ChecklistItem(
                        id = "item_6_1",
                        clauseRef = "6.1.2",
                        requirementText = "Is a systematic hazard identification and risk assessment process maintained?",
                        guidanceNotes = "Sample risk assessments, JSA/RAMS documents, and routine vs non-routine task evaluations.",
                        isMandatory = true
                    ),
                    ChecklistItem(
                        id = "item_6_2",
                        clauseRef = "6.2",
                        requirementText = "Are measurable OH&S objectives established at relevant functions and levels?",
                        guidanceNotes = "Check target tracking dashboards, action plans, and progress tracking.",
                        isMandatory = true
                    )
                )
            ),
            ChecklistSection(
                id = "sec_iso_8",
                sectionTitle = "Clause 8: Operation & Emergency Preparedness",
                items = listOf(
                    ChecklistItem(
                        id = "item_8_1",
                        clauseRef = "8.1.2",
                        requirementText = "Is the hierarchy of controls (eliminate, substitute, engineering, administrative, PPE) applied to operational risks?",
                        guidanceNotes = "Inspect work floor controls, permits to work, and engineering safeguards.",
                        isMandatory = true
                    ),
                    ChecklistItem(
                        id = "item_8_2",
                        clauseRef = "8.2",
                        requirementText = "Are emergency response procedures tested, trained, and periodically reviewed?",
                        guidanceNotes = "Check fire drill reports, spill response drills, and emergency coordinator rosters.",
                        isMandatory = true
                    )
                )
            )
        )
    )

    val siteSafetyInspectionTemplate = ChecklistTemplate(
        id = "tpl_site_safety",
        name = "Generic Site & Field Safety Inspection",
        description = "Physical site audit covering housekeeping, PPE, electrical, and hazard controls",
        standardOrCategory = "HSE Site Standard",
        sections = listOf(
            ChecklistSection(
                id = "sec_site_1",
                sectionTitle = "Housekeeping & Access",
                items = listOf(
                    ChecklistItem(
                        id = "site_1_1",
                        clauseRef = "SEC-01.1",
                        requirementText = "Walkways, stairways, and emergency exits are clear of obstructions and tripping hazards.",
                        guidanceNotes = "Inspect floor clutter, cables on pathways, and illuminated exit signage.",
                        isMandatory = true
                    ),
                    ChecklistItem(
                        id = "site_1_2",
                        clauseRef = "SEC-01.2",
                        requirementText = "Adequate lighting is functioning in work areas, corridors, and emergency routes.",
                        guidanceNotes = "Check light levels and emergency battery backup lights.",
                        isMandatory = false
                    )
                )
            ),
            ChecklistSection(
                id = "sec_site_2",
                sectionTitle = "Personal Protective Equipment (PPE)",
                items = listOf(
                    ChecklistItem(
                        id = "site_2_1",
                        clauseRef = "SEC-02.1",
                        requirementText = "Personnel in active work zones are wearing mandated PPE (hard hat, safety boots, high-vis vest).",
                        guidanceNotes = "Conduct physical sampling of workers on site.",
                        isMandatory = true
                    ),
                    ChecklistItem(
                        id = "site_2_2",
                        clauseRef = "SEC-02.2",
                        requirementText = "PPE is maintained in good condition and stored appropriately when not in use.",
                        guidanceNotes = "Check PPE storage lockers and inspection dates on harnesses/helmets.",
                        isMandatory = true
                    )
                )
            ),
            ChecklistSection(
                id = "sec_site_3",
                sectionTitle = "Electrical & Fire Safety",
                items = listOf(
                    ChecklistItem(
                        id = "site_3_1",
                        clauseRef = "SEC-03.1",
                        requirementText = "Fire extinguishers are inspected, tagged, unobstructed, and within valid service date.",
                        guidanceNotes = "Verify pressure gauge indicators and monthly inspection tags.",
                        isMandatory = true
                    ),
                    ChecklistItem(
                        id = "site_3_2",
                        clauseRef = "SEC-03.2",
                        requirementText = "Electrical panels and distribution boards are closed, labeled, and free of exposed wiring.",
                        guidanceNotes = "Inspect LOTO compliance and panel door latches.",
                        isMandatory = true
                    )
                )
            )
        )
    )

    val iso9001Template = ChecklistTemplate(
        id = "tpl_iso_9001",
        name = "ISO 9001:2015 Quality Management System",
        description = "Process and document review audit checklist for Quality Management",
        standardOrCategory = "ISO 9001:2015",
        sections = listOf(
            ChecklistSection(
                id = "sec_qms_1",
                sectionTitle = "Clause 7.5: Documented Information",
                items = listOf(
                    ChecklistItem(
                        id = "qms_1_1",
                        clauseRef = "7.5.2",
                        requirementText = "Are documents appropriately identified, formatted, reviewed, and approved prior to issue?",
                        guidanceNotes = "Examine document headers, version numbers, and approval signatures.",
                        isMandatory = true
                    ),
                    ChecklistItem(
                        id = "qms_1_2",
                        clauseRef = "7.5.3",
                        requirementText = "Is documented information controlled to ensure availability and protection against loss of confidentiality/integrity?",
                        guidanceNotes = "Check access controls, master document register, and disposal of obsolete files.",
                        isMandatory = true
                    )
                )
            ),
            ChecklistSection(
                id = "sec_qms_2",
                sectionTitle = "Clause 8.4: Control of Externally Provided Processes",
                items = listOf(
                    ChecklistItem(
                        id = "qms_2_1",
                        clauseRef = "8.4.1",
                        requirementText = "Are suppliers evaluated, selected, and monitored against defined quality criteria?",
                        guidanceNotes = "Review approved vendor list (AVL), supplier scorecard, and evaluation frequency.",
                        isMandatory = true
                    )
                )
            )
        )
    )

    val allStarterTemplates = listOf(iso45001Template, siteSafetyInspectionTemplate, iso9001Template)
}
