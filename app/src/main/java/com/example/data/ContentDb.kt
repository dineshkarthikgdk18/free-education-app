package com.example.data

import com.example.data.models.*

object ContentDb {

    fun getInitialCategories(): List<ExamCategory> {
        return listOf(
            ExamCategory(
                id = "ts_ssc",
                name = "TS SSC",
                fullName = "Telangana SSC (Class 10)",
                icon = "school",
                subjects = listOf(
                    Subject(
                        id = "ts_ssc_maths",
                        name = "Mathematics",
                        icon = "calculate",
                        textbooks = listOf(
                            Textbook(
                                id = "ts_ssc_maths_tb1",
                                title = "TS SSC Board Mathematics",
                                author = "State Council of Educational Research & Training",
                                totalChapters = 3,
                                chapters = listOf(
                                    Chapter(
                                        id = "ts_ssc_maths_c1",
                                        number = 1,
                                        title = "Real Numbers",
                                        docContent = """
                                            # Chapter 1: Real Numbers
                                            
                                            Real Numbers consist of all rational numbers and irrational numbers. In other words, physical quantities that can be represented on an infinite number line.
                                            
                                            ## 1. Euclid's Division Lemma
                                             Euclid's Division Lemma states that for any two positive integers a and b, there exist unique integers q and r satisfying:
                                            $$ a = bq + r, \quad 0 \leq r < b $$
                                            where q is the quotient and r is the remainder. We can recursively use this algorithm to compute the Highest Common Factor (HCF) of any two positive integers.
                                            
                                            ## 2. Fundamental Theorem of Arithmetic
                                            Every composite number can be uniquely expressed (factorised) as a product of prime numbers, apart from the order in which the prime factors occur. 
                                            $$ x = p_1 \cdot p_2 \cdot p_3 \dots p_n $$
                                            This is highly crucial for resolving mathematical conjectures and finding Lowest Common Multiples (LCM) and HCF of larger numerals.
                                            
                                            ## 3. Real-life Applications
                                            Real numbers govern coordinates, scientific measurements, financial spreadsheets, and engineering dimensions. Without precise understanding of irrational fractions (like pi), constructing stable structural designs is impossible.
                                        """.trimIndent(),
                                        solutions = listOf(
                                            QuestionSolution(
                                                question = "Use Euclid's division algorithm to find the HCF of 135 and 225.",
                                                solution = "Step 1: Since 225 > 135, apply division lemma: 225 = 135 * 1 + 90.\nStep 2: Since r = 90 != 0, apply division lemma to 135 and 90: 135 = 90 * 1 + 45.\nStep 3: Since r = 45 != 0, apply lemma to 90 and 45: 90 = 45 * 2 + 0.\nStep 4: The remainder is 0, so the HCF is the last divisor, which is 45.",
                                                tags = listOf("Euclid Lemma", "SSC 2024 Exam")
                                            ),
                                            QuestionSolution(
                                                question = "Show that every positive even integer is of the form 2q, and that every positive odd integer is of the form 2q + 1, where q is some integer.",
                                                solution = "Let a be any positive integer and b = 2.\nBy Euclid's division lemma, a = 2q + r for some integer q >= 0, and r = 0 or r = 1.\nCase 1: If r = 0, then a = 2q (which is divisible by 2, hence even).\nCase 2: If r = 1, then a = 2q + 1 (which is not divisible by 2, hence odd).\nThus proved.",
                                                tags = listOf("Proofs", "Important")
                                            )
                                        )
                                    ),
                                    Chapter(
                                        id = "ts_ssc_maths_c2",
                                        number = 2,
                                        title = "Sets",
                                        docContent = """
                                            # Chapter 2: Sets
                                            
                                            A set is a well-defined collection of distinct objects or elements.
                                            
                                            ## 1. Representation of Sets
                                            Sets are typically denoted by CAPITAL letters. There are two primary methods to represent a set:
                                            1. **Roster or Tabular form**: All elements are written separated by commas inside braces. E.g., A = {1, 2, 3, 4, 5}
                                            2. **Set-Builder form**: We write a rule/condition that defines the membership. E.g., A = {x : x is a positive integer less than 6}
                                            
                                            ## 2. Types of Sets
                                            - **Empty Set (Null set)**: Contains no elements. Represented by {} or phi.
                                            - **Finite and Infinite Sets**: Sets with countable and uncountable elements respectively.
                                            - **Equal Sets**: Two sets containing identical elements.
                                            
                                            ## 3. Basic Set Operations
                                            - **Union (A U B)**: Elements in A, or in B, or in both.
                                            - **Intersection (A n B)**: Elements present in both A and B.
                                            - **Difference (A - B)**: Elements present in A but not in B.
                                        """.trimIndent(),
                                        solutions = listOf(
                                            QuestionSolution(
                                                question = "If A = {1, 2, 3, 4} and B = {3, 4, 5, 6}, find A U B and A n B.",
                                                solution = "A U B = {1, 2, 3, 4} U {3, 4, 5, 6} = {1, 2, 3, 4, 5, 6}\n\nA n B = {1, 2, 3, 4} n {3, 4, 5, 6} = {3, 4}",
                                                tags = listOf("Set Operations")
                                            )
                                        )
                                    )
                                )
                            )
                        ),
                        pyqs = listOf(
                            PyqPaper(
                                id = "ts_ssc_maths_pyq2025",
                                year = 2025,
                                examName = "TS SSC Mathematics Board Paper",
                                type = "Regular",
                                fullDocContent = """
                                    # TS SSC Board Mathematics Question Paper (2025)
                                    Time: 3 Hours | Max Marks: 80
                                    
                                    ## Section I (Answer all questions - 6x2 = 12 Marks)
                                    1. Find HCF of 96 and 404 by prime factorization.
                                    2. Write matching subset expressions for A={1,2} and B={1,2,3,4}.
                                    
                                    ## Section II (Answer all questions - 6x4 = 24 Marks)
                                    3. Solve the system of linear equations: 2x + 3y = 9, 3x + 4y = 5.
                                    
                                    ## Section III (Answer all questions - 4x8 = 32 Marks)
                                    4. Prove that sqrt(5) is irrational.
                                """.trimIndent(),
                                solutions = listOf(
                                    QuestionSolution(
                                        question = "Find HCF of 96 and 404 by prime factorization.",
                                        solution = "Prime factors of 96 = 2 * 2 * 2 * 2 * 2 * 3 = 2^5 * 3\nPrime factors of 404 = 2 * 2 * 101 = 2^2 * 101\nCommon factor is 2^2 = 4.\nHCF is 4.",
                                        tags = listOf("Prime Factorization", "Section I")
                                    ),
                                    QuestionSolution(
                                        question = "Prove that sqrt(5) is irrational.",
                                        solution = "Let us assume to the contrary that sqrt(5) is rational.\nThen, sqrt(5) = a/b where a and b are co-prime integers (b != 0).\nSquaring: 5 = a^2 / b^2  =>  5b^2 = a^2.\nSince 5 divides a^2, 5 divides a. So, a = 5c.\nSubstituting: 5b^2 = (5c)^2 = 25c^2  => b^2 = 5c^2.\nSince 5 divides b^2, 5 divides b.\nThis means a and b have a common factor of 5, which contradicts that a and b are co-prime.\nTherefore, sqrt(5) must be irrational.",
                                        tags = listOf("Theorem Proof", "Section III")
                                    )
                                )
                            )
                        ),
                        importantQuestions = listOf(
                            ImportantQuestionGroup(
                                id = "ts_ssc_maths_imp1",
                                chapterName = "Real Numbers",
                                weightage = "8 Marks Major",
                                questions = listOf(
                                    QuestionSolution(
                                        question = "Explain Euclid's Division Lemma and evaluate HCF of 455 and 42.",
                                        solution = "455 = 42 * 10 + 35.\n42 = 35 * 1 + 7.\n35 = 7 * 5 + 0.\nRemainder is zero, HCF is 7.",
                                        tags = listOf("Euclid", "Expected 2027")
                                    )
                                )
                            )
                        )
                    ),
                    Subject(
                        id = "ts_ssc_science",
                        name = "Physical Science",
                        icon = "science",
                        textbooks = listOf(
                            Textbook(
                                id = "ts_ssc_sci_tb1",
                                title = "TS SSC Board Physical Science",
                                author = "SCERT Telangana",
                                totalChapters = 1,
                                chapters = listOf(
                                    Chapter(
                                        id = "ts_ssc_sci_c1",
                                        number = 1,
                                        title = "Reflection of Light at Curved Surfaces",
                                        docContent = """
                                            # Chapter 1: Reflection of Light at Curved Surfaces
                                            
                                            When light falls on surfaces, it bounces back. Curved surfaces reflect light uniquely depending on boundary angles.
                                            
                                            ## 1. Convex and Concave Mirrors
                                            - **Concave Mirror**: Reflecting surface curved inwards. It is a converging mirror.
                                            - **Convex Mirror**: Reflecting surface curved outwards. It is a diverging mirror.
                                            
                                            ## 2. Mirror Equation
                                            The relationship between object distance (u), image distance (v), and focal length (f) is given by:
                                            $$ \frac{1}{f} = \frac{1}{v} + \frac{1}{u} $$
                                            Sign conventions are highly critical: distances in the direction of incident light are positive.
                                        """.trimIndent(),
                                        solutions = listOf(
                                            QuestionSolution(
                                                question = "State Mirror formula and explain each terms.",
                                                solution = "Formula: 1/f = 1/v + 1/u.\nu = Object distance from pole\nv = Image distance from pole\nf = Focal length of mirror (which is Radius of Curvature R divided by 2).",
                                                tags = listOf("Formulas")
                                            )
                                        )
                                    )
                                )
                            )
                        ),
                        pyqs = emptyList(),
                        importantQuestions = emptyList()
                    )
                )
            ),
            ExamCategory(
                id = "cbse_10",
                name = "CBSE X",
                fullName = "CBSE Class 10 Board",
                icon = "workspace_premium",
                subjects = listOf(
                    Subject(
                        id = "cbse_10_science",
                        name = "Science",
                        icon = "menu_book",
                        textbooks = listOf(
                            Textbook(
                                id = "cbse_10_sci_tb1",
                                title = "NCERT Science Class X",
                                author = "NCERT Delhi",
                                totalChapters = 1,
                                chapters = listOf(
                                    Chapter(
                                        id = "cbse_10_sci_c1",
                                        number = 1,
                                        title = "Chemical Reactions and Equations",
                                        docContent = """
                                            # Chapter 1: Chemical Reactions and Equations
                                            
                                            Whenever a chemical change occurs, a chemical reaction is said to have taken place.
                                            
                                            ## 1. Elements of a Chemical Reaction
                                            A chemical reaction is represented by a Chemical Equation using symbols and formulae of reactants and products, and balancing them obeys the Law of Conservation of Mass.
                                            
                                            ## 2. Types of Chemical Reactions
                                            - **Combination Reaction**: Single product from two/more reactants. E.g., C + O2 -> CO2
                                            - **Decomposition Reaction**: Single reactant breaks into simpler products.
                                            - **Displacement Reaction**: More active element displaces a less active element.
                                            
                                            ## 3. Corrosion and Rancidity
                                            Oxidation has damaging effects on metals (rusting) and fats/oils in food (rancidity). Antioxidants are added to food to prevent rancidity.
                                        """.trimIndent(),
                                        solutions = listOf(
                                            QuestionSolution(
                                                question = "Why should we clean a magnesium ribbon before burning it in air?",
                                                solution = "Magnesium ribbon is cleaned to remove the protective layer of basic magnesium carbonate from its surface, so it can burn readily in air with a dazzling white flame.",
                                                tags = listOf("In-text Qs")
                                            )
                                        )
                                    )
                                )
                            )
                        ),
                        pyqs = emptyList(),
                        importantQuestions = emptyList()
                    )
                )
            ),
            ExamCategory(
                id = "intermediate",
                name = "Intermediate",
                fullName = "Telangana Board of Intermediate Education",
                icon = "menu_book",
                subjects = listOf(
                    Subject(
                        id = "inter_maths1a",
                        name = "Mathematics 1A",
                        icon = "analytics",
                        textbooks = listOf(
                            Textbook(
                                id = "inter_m1a_tb",
                                title = "Junior Inter Mathematics IA",
                                author = "Telugu Academy Hyderabad",
                                totalChapters = 1,
                                chapters = listOf(
                                    Chapter(
                                        id = "inter_m1a_c1",
                                        number = 1,
                                        title = "Functions & Relations",
                                        docContent = """
                                            # Chapter 1: Functions
                                            
                                            A fundamental mathematical structure connecting two sets.
                                            
                                            ## 1. Definition of Function
                                            A relation f from a set A to set B is a function if every element x in A is associated with a unique element y in B. Written as f: A -> B.
                                            
                                            ## 2. Types of Functions
                                            - **Injective (One-to-One)**: f(x1) = f(x2) implies x1 = x2.
                                            - **Surjective (Onto)**: Range(f) = Co-domain B.
                                            - **Bijective (One-One & Onto)**: Both injective and surjective. Bijective functions possess an inverse function f^-1.
                                        """.trimIndent(),
                                        solutions = listOf(
                                            QuestionSolution(
                                                question = "If f: R -> R is defined by f(x) = (3x-7)/4, prove f is bijection and find f^-1.",
                                                solution = "Part 1 (One-One): Let f(x1)=f(x2) => (3x1-7)/4 = (3x2-7)/4 => 3x1 = 3x2 => x1=x2. Thus, f is injective.\n\nPart 2 (Onto): Let y = (3x-7)/4 => 4y = 3x - 7 => x = (4y+7)/3 in R. So f is surjective.\n\nPart 3 (Inverse): Since f is bijection, f^-1(y) = (4y+7)/3. Thus f^-1(x) = (4x+7)/3.",
                                                tags = listOf("Bijection Proof", "Intermediate IPE")
                                            )
                                        )
                                    )
                                )
                            )
                        ),
                        pyqs = emptyList(),
                        importantQuestions = emptyList()
                    )
                )
            ),
            ExamCategory(
                id = "eamcet",
                name = "EAMCET / EAPCET",
                fullName = "TGEAPCET / AP EAPCET Entrance",
                icon = "psychology",
                subjects = listOf(
                    Subject(
                        id = "eamcet_physics",
                        name = "Physics",
                        icon = "bolt",
                        textbooks = emptyList(),
                        pyqs = listOf(
                            PyqPaper(
                                id = "eamcet_phy_pyq1",
                                year = 2025,
                                examName = "TGEAPCET Physics Paper Shift-1",
                                type = "Entrance Exam",
                                fullDocContent = """
                                    # TGEAPCET 2025 Physics Question Bank (High Weightage)
                                    
                                    1. A projectile is thrown with velocity v at angle theta. What is the relation of maximum height to horizontal range?
                                    2. Ideal gas expands isothermally. Explain work done.
                                """.trimIndent(),
                                solutions = listOf(
                                    QuestionSolution(
                                        question = "If R = 4H, find the angle of projection.",
                                        solution = "Formula for Range (R) = u^2 sin(2θ) / g\nFormula for Height (H) = u^2 sin^2(θ) / 2g\nGiven R = 4H, so:\nu^2 (2 sinθ cosθ) / g = 4 * (u^2 sin^2 θ / 2g)\n2 sinθ cosθ = 2 sin^2 θ\ncosθ = sinθ => tanθ = 1\nHence θ = 45 degrees.",
                                        tags = listOf("Projectile Motion", "TGEAPCET")
                                    )
                                )
                            )
                        ),
                        importantQuestions = emptyList()
                    )
                )
            )
        )
    }

    fun getInitialQuizzes(): List<Quiz> {
        return listOf(
            Quiz(
                id = "quiz_ssc_maths_real_nums",
                title = "Real Numbers Quick Quiz",
                examCategory = "TS SSC",
                subject = "Mathematics",
                durationMinutes = 5,
                type = "quiz",
                questions = listOf(
                    QuizQuestion(
                        id = "q1",
                        questionText = "Which of the following is an irrational number?",
                        options = listOf("3.14", "22/7", "sqrt(2)", "0.333..."),
                        correctAnswerIndex = 2,
                        explanation = "sqrt(2) is a non-terminating, non-repeating decimal, making it irrational. 22/7 and 3.14 are rational approximations."
                    ),
                    QuizQuestion(
                        id = "q2",
                        questionText = "For positive integers a and b, Euclid's lemma writes a = bq + r. What is the bound on r?",
                        options = listOf("0 < r < b", "0 <= r < b", "0 <= r <= b", "r > b"),
                        correctAnswerIndex = 1,
                        explanation = "The remainder r must be non-negative and strictly less than the divisor b. So, 0 <= r < b."
                    ),
                    QuizQuestion(
                        id = "q3",
                        questionText = "The HCF of any two consecutive prime numbers is:",
                        options = listOf("0", "1", "The product of numbers", "Their average"),
                        correctAnswerIndex = 1,
                        explanation = "Prime numbers have no common factors other than 1. Therefore, their HCF is always 1."
                    )
                )
            ),
            Quiz(
                id = "mock_eamcet_full_1",
                title = "TGEAPCET grand Mock Test (Physics & Chemistry)",
                examCategory = "EAMCET / EAPCET",
                subject = "General Mock Exam",
                durationMinutes = 8,
                type = "mock",
                questions = listOf(
                    QuizQuestion(
                        id = "em1",
                        questionText = "A bullet fired from a rifle travels 600m in 1.2s. If the air resistance is negligible, the acceleration of the projectile during its flight is:",
                        options = listOf("9.8 m/s^2 downwards", "0 m/s^2", "Varying with velocity", "490 m/s^2"),
                        correctAnswerIndex = 0,
                        explanation = "Once the bullet leaves the barrel, the only force acting on it is gravity. Therefore, its acceleration is g = 9.8 m/s^2 downwards."
                    ),
                    QuizQuestion(
                        id = "em2",
                        questionText = "Which thermodynamic process maintains constant heat content (Q)?",
                        options = listOf("Isothermal", "Isobaric", "Adiabatic", "Isochoric"),
                        correctAnswerIndex = 2,
                        explanation = "In an adiabatic process, there is no heat transfer (dQ = 0). Heat content remains constant."
                    ),
                    QuizQuestion(
                        id = "em3",
                        questionText = "The unit of electric potential difference is:",
                        options = listOf("Ampere", "Ohm", "Volt", "Coulomb"),
                        correctAnswerIndex = 2,
                        explanation = "Volt is the SI unit of electric potential difference (Work done per unit charge)."
                    )
                )
            ),
            Quiz(
                id = "quiz_cbse_chem",
                title = "CBSE Chemical Reactions Test",
                examCategory = "CBSE X",
                subject = "Science",
                durationMinutes = 4,
                type = "quiz",
                questions = listOf(
                    QuizQuestion(
                        id = "c1",
                        questionText = "When magnesium burns in air, it produces elements inside a basic powder. What colour is the flame?",
                        options = listOf("Blue", "Dazzling white", "Yellowish red", "Green"),
                        correctAnswerIndex = 1,
                        explanation = "Magnesium burns with a dazzling white flame to form white magnesium oxide basic powder."
                    )
                )
            )
        )
    }
}
