-- Content module: emergency numbers move into the Resource Directory, plus seed data.
-- Article texts are short summaries written for MemConnect; the full articles are at the source links
-- (Alzheimer's Association, alz.org). Resource contact details were checked against public listings (Dec 2026).

-- ============================================================
-- Schema changes
-- ============================================================
-- Emergency numbers are now resources (is_emergency_number = true)
DROP TABLE emergency_contact;

ALTER TABLE resource
    ADD COLUMN opening_hours        VARCHAR(300),
    ADD COLUMN is_emergency_number  BOOLEAN     NOT NULL DEFAULT FALSE,
    ADD COLUMN emergency_level      VARCHAR(20) CHECK (emergency_level IN ('URGENT', 'SUPPORT')),
    ADD COLUMN sort_order           INT         NOT NULL DEFAULT 0;
CREATE INDEX idx_resource_emergency ON resource (is_emergency_number) WHERE is_emergency_number;

-- Reading order of Knowledge Base topics
ALTER TABLE article ADD COLUMN sort_order INT NOT NULL DEFAULT 0;

-- ============================================================
-- Knowledge Base categories
-- ============================================================
INSERT INTO category (type, name, slug, description, icon, color, sort_order) VALUES
    ('KNOWLEDGE', 'Understanding Dementia', 'understanding', 'What dementia and Alzheimer''s are', 'book-open', 'teal', 1),
    ('KNOWLEDGE', 'Signs & Getting Help', 'signs', 'Warning signs and what to do about them', 'search', 'blue', 2),
    ('KNOWLEDGE', 'Diagnosis & Treatment', 'diagnosis-treatment', 'Diagnosis, stages, treatment and research', 'stethoscope', 'purple', 3);

-- ============================================================
-- Knowledge Base articles (in reading order)
-- ============================================================
INSERT INTO article (title, summary, body, source, icon, category_id, sort_order) VALUES
(
 'What Is Dementia?',
 'Dementia is an umbrella term for a decline in memory and thinking that affects daily life.',
 $$Dementia is not one disease. It is a general term for a loss of memory, language, problem-solving and other thinking skills that is serious enough to get in the way of everyday life.

It happens when diseases damage brain cells and disturb how they communicate with each other. Alzheimer's disease is by far the most common cause (around 60 to 80 percent of cases). Vascular dementia, caused by damaged or blocked blood vessels in the brain, is the second most common. Some people have more than one type at the same time (mixed dementia). Other forms include Lewy body dementia and frontotemporal dementia.

Common early signs include trouble with short-term memory, keeping track of belongings, paying bills, planning meals or remembering appointments. Most dementias are progressive: they start slowly and get worse over time, and they also affect mood, behaviour and relationships.

Some problems that look like dementia can be treated, for example depression, side effects of medication, thyroid problems, vitamin deficiencies or heavy drinking. That is why it is important to see a doctor early.

Dementia is not a normal part of getting older, and "senility" is an outdated term.$$,
 'https://www.alz.org/alzheimers-dementia/what-is-dementia', 'file-text',
 (SELECT id FROM category WHERE type = 'KNOWLEDGE' AND slug = 'understanding'), 10
),
(
 'What Is Alzheimer''s Disease?',
 'The most common cause of dementia: how it affects the brain and how it progresses.',
 $$Alzheimer's disease is a brain disease and the most common cause of dementia. It slowly damages memory, thinking and, over time, the ability to carry out everyday tasks.

Age is the biggest known risk factor, and most people with Alzheimer's are 65 or older. It is still not a normal part of ageing. When it starts before 65, it is called younger-onset or early-onset Alzheimer's.

In the brain, two changes play a key role: plaques (clumps of a protein called beta-amyloid between nerve cells) and tangles (twisted fibres of a protein called tau inside cells). Together they damage and eventually kill brain cells.

The first sign is often difficulty remembering things that were learned recently. As the disease progresses, people may become confused about time and place, find it hard to follow a conversation and, in the late stage, need help with almost everything. On average, people live four to eight years after diagnosis, but some live for twenty years or more.

There is no cure yet. Some newer medicines can slow decline in the early stage, and other treatments can ease symptoms for a while and improve quality of life.$$,
 'https://www.alz.org/alzheimers-dementia/what-is-alzheimers', 'brain',
 (SELECT id FROM category WHERE type = 'KNOWLEDGE' AND slug = 'understanding'), 20
),
(
 'Dementia or Alzheimer''s: What Is the Difference?',
 'Dementia describes a group of symptoms; Alzheimer''s is one specific disease that causes them.',
 $$People often use the two words as if they meant the same thing, but they don't.

Dementia describes a group of symptoms: a decline in memory, reasoning or other thinking skills, together with changes in daily functioning and behaviour. It is caused by an underlying brain disease.

Alzheimer's disease is one of those diseases, and the most common one. It usually affects the part of the brain linked to learning first, so forgetting new information is typically the earliest sign. Later it can lead to disorientation, confusion, behaviour changes and, eventually, difficulty speaking, swallowing and walking.

Other causes of dementia include:
- Vascular dementia (problems with blood flow in the brain)
- Dementia with Lewy bodies
- Frontotemporal dementia
- Mixed dementia (more than one cause at the same time)
- Dementia linked to Parkinson's or Huntington's disease

Knowing the exact cause matters, because it affects treatment, care and planning. A doctor, often together with a specialist, can find out which type it is.$$,
 'https://www.alz.org/alzheimers-dementia/difference-between-dementia-and-alzheimer-s', 'git-compare',
 (SELECT id FROM category WHERE type = 'KNOWLEDGE' AND slug = 'understanding'), 30
),
(
 '10 Early Signs of Alzheimer''s',
 'Ten warning signs and how they differ from normal changes with age.',
 $$Everyone forgets things sometimes. The signs below are different because they keep coming back and make daily life harder. Next to each sign is a typical, harmless change for comparison.

1. Memory loss that disrupts daily life, such as asking the same question again and again. (Normal: forgetting a name and remembering it later.)
2. Trouble planning or solving problems, such as following a recipe or keeping track of bills. (Normal: an occasional mistake with the household budget.)
3. Difficulty with familiar tasks, such as driving a known route. (Normal: needing help with a new device setting.)
4. Losing track of dates, seasons or where one is. (Normal: mixing up the day of the week, then working it out.)
5. Problems judging distances, colours or reading. (Normal: vision changes from cataracts.)
6. New problems with words when speaking or writing. (Normal: sometimes searching for the right word.)
7. Putting things in odd places and not being able to retrace steps. (Normal: misplacing glasses now and then.)
8. Poor judgement, for example with money or personal care. (Normal: a single bad decision.)
9. Withdrawing from hobbies, work or friends. (Normal: occasionally not feeling like going out.)
10. Changes in mood and personality, such as becoming confused, suspicious, anxious or easily upset. (Normal: getting irritated when a routine is disrupted.)

If you notice any of these signs in yourself or someone close to you, don't ignore them. Make an appointment with a doctor. Finding out early gives more options for treatment, support and planning.$$,
 'https://www.alz.org/alzheimers-dementia/10_signs', 'list-checks',
 (SELECT id FROM category WHERE type = 'KNOWLEDGE' AND slug = 'signs'), 40
),
(
 'Worried About Your Own Memory?',
 'What to do if you notice changes in your own memory or thinking.',
 $$Noticing changes in your own memory can be frightening. Many causes are treatable, so it is worth looking into calmly and early.

What you can do:
- Write down what has changed: what happened, when, and how often.
- Think about other factors that can affect memory, such as stress, poor sleep, depression, diabetes or other health problems, and new medication.
- Talk to someone you trust at a time and place where you feel comfortable.
- See your doctor for a full check-up. Taking a family member or friend along can help you remember what was said.

Why an early check helps:
- If the cause is treatable, it can be dealt with.
- If it is dementia, you can plan for the future while you can still make your own decisions.
- You get access to support services, and you can find out about treatment options.

The MemConnect Resource Directory lists local counselling services and dementia service points that can help you with first questions.$$,
 'https://www.alz.org/alzheimers-dementia/memory-loss-concerns', 'help-circle',
 (SELECT id FROM category WHERE type = 'KNOWLEDGE' AND slug = 'signs'), 50
),
(
 'Talking to Someone About Memory Concerns',
 'Steps for a caring conversation with a family member or friend whose memory worries you.',
 $$Raising memory concerns with someone you love is hard. These steps can make the conversation easier.

1. Note the specific changes you have seen in memory, thinking or behaviour.
2. Consider other explanations, such as stress, illness, depression or medication.
3. Learn the warning signs of dementia and why an early diagnosis helps.
4. Ask other family members or friends whether they have noticed the same things.
5. Decide who is best placed to talk. Usually a one-to-one conversation with someone the person trusts works best.
6. Choose a quiet, comfortable time and place, and don't put it off for too long.
7. Prepare what you want to say. Share your concern gently and ask how they feel about it.
8. Offer to go with them to the doctor.
9. Expect that it may take more than one conversation. Make a short note after each one.
10. Get support for yourself too: counselling services and support groups can help with next steps.

Stay patient and respectful. The goal is not to win an argument but to help the person get checked and supported.$$,
 'https://www.alz.org/alzheimers-dementia/10-steps', 'messages-square',
 (SELECT id FROM category WHERE type = 'KNOWLEDGE' AND slug = 'signs'), 60
),
(
 'How Dementia Is Diagnosed',
 'There is no single test: what doctors look at and what to expect.',
 $$There is no single test for Alzheimer's or other dementias. Doctors put together several pieces of information:

- Medical history: symptoms, how they started, other illnesses and medication. A family member's view is often very helpful.
- Tests of memory and thinking: short questionnaires and tasks that check memory, attention, language and problem-solving.
- Physical and neurological examination: reflexes, coordination, eye movement, speech and senses.
- Blood and other lab tests: to rule out treatable causes such as thyroid problems or vitamin deficiencies.
- Brain imaging: MRI, CT or PET scans can show changes in the brain and rule out other causes such as a stroke or tumour.

Your family doctor is usually the first step and may refer you to a specialist, such as a neurologist, psychiatrist or geriatrician, or to a memory clinic.

Before the appointment, write down your questions and the changes you have noticed, and bring a list of all medicines. An early, accurate diagnosis helps people get the right treatment and support and plan ahead.$$,
 'https://www.alz.org/alzheimers-dementia/diagnosis', 'stethoscope',
 (SELECT id FROM category WHERE type = 'KNOWLEDGE' AND slug = 'diagnosis-treatment'), 70
),
(
 'The Stages of Alzheimer''s',
 'Early, middle and late stage: typical changes and what kind of support helps.',
 $$Alzheimer's usually progresses slowly through three broad stages. The stages overlap, and every person's experience is different. Changes in the brain start years before the first symptoms.

Early stage (mild)
The person often still lives independently, drives, works and meets friends. Typical problems are finding the right word, remembering names, forgetting something just read, misplacing valuable items and finding planning or organising harder. This is a good time to make legal, financial and care plans together, while the person can take part in decisions.

Middle stage (moderate)
This is usually the longest stage and can last many years. The person may forget events from their own life, be confused about where they are or what day it is, have mood changes, sleep problems or trouble with continence, wander, or become suspicious. They can still do many things with help, so it helps to simplify tasks and keep routines. Day centres and short breaks (respite care) give caregivers time to rest. Making the home safer becomes important.

Late stage (severe)
The person gradually loses the ability to respond to their surroundings, hold a conversation and control movement, including walking and swallowing. They need care around the clock and are more prone to infections such as pneumonia. Calm music, gentle touch and a familiar presence can still bring comfort. Palliative and hospice care focus on comfort and dignity.$$,
 'https://www.alz.org/alzheimers-dementia/stages', 'trending-down',
 (SELECT id FROM category WHERE type = 'KNOWLEDGE' AND slug = 'diagnosis-treatment'), 80
),
(
 'Treatment Options',
 'There is no cure yet, but medicines and non-drug approaches can help.',
 $$There is currently no cure for Alzheimer's disease, but treatment can make a real difference.

Medicines that target the disease
Newer antibody medicines, such as lecanemab and donanemab, remove beta-amyloid from the brain and can slow decline in people in the early stage of Alzheimer's. They are not suitable for everyone, need regular check-ups and can have side effects. Whether they are available and covered depends on the country, so ask your doctor.

Medicines for symptoms
Other medicines can ease memory and thinking problems for a while, or help with symptoms such as sleep problems, anxiety or agitation.

Non-drug approaches
Daily routines, physical activity, social contact, memory training, music and a calm, safe home can help with behaviour changes and improve quality of life, both for the person with dementia and for their family.

Questions to ask your doctor
- Which options fit this stage and this person?
- What benefits can we expect, and what are the risks and side effects?
- How will we know whether the treatment is working?

Treatment plans change over time, so review them regularly with the care team.$$,
 'https://www.alz.org/alzheimers-dementia/treatments', 'pill',
 (SELECT id FROM category WHERE type = 'KNOWLEDGE' AND slug = 'diagnosis-treatment'), 90
),
(
 'Research and How to Take Part',
 'Where dementia research stands today and how people can contribute.',
 $$Research on Alzheimer's and other dementias has made major progress, and new studies start every year.

Main areas of research:
- Earlier diagnosis, including blood tests and brain scans that can detect changes before symptoms appear.
- Prevention and risk reduction. There are no definite answers yet, but a large lifestyle study (U.S. POINTER) found that a programme combining healthy eating, physical activity, mental and social activity and regular health checks improved thinking skills in older adults at risk.
- New treatments, tested in clinical trials.
- Brain donation, which helps scientists compare healthy brains with those affected by disease.

How you can take part:
- Join a clinical trial. Many studies need volunteers both with and without memory problems.
- Ask your doctor or a memory clinic about current studies near you.
- Consider brain donation, after talking it through with your family.

Taking part in research helps future generations and can give participants access to new approaches and close medical follow-up.$$,
 'https://www.alz.org/alzheimers-dementia/research-and-progress', 'flask-conical',
 (SELECT id FROM category WHERE type = 'KNOWLEDGE' AND slug = 'diagnosis-treatment'), 100
);

-- ============================================================
-- Resource Directory (Linz) and emergency numbers (Austria)
-- ============================================================
INSERT INTO resource (name, category_id, description, address, postal_code, city, phone, email, website,
                      opening_hours, is_emergency_number, emergency_level, sort_order) VALUES
-- Emergency numbers (shown on the Emergency Contacts page)
('Medical emergency / ambulance', (SELECT id FROM category WHERE type = 'RESOURCE' AND slug = 'emergency'),
 'Urgent medical assistance and ambulance.', NULL, NULL, NULL, '144', NULL, NULL, '24/7', TRUE, 'URGENT', 1),
('Police', (SELECT id FROM category WHERE type = 'RESOURCE' AND slug = 'emergency'),
 'Immediate danger or a missing person.', NULL, NULL, NULL, '133', NULL, NULL, '24/7', TRUE, 'URGENT', 2),
('Crisis & emotional support', (SELECT id FROM category WHERE type = 'RESOURCE' AND slug = 'emergency'),
 'Confidential support, including for caregivers.', NULL, NULL, NULL, '142', NULL, NULL, '24/7', TRUE, 'SUPPORT', 3),

-- Emergency services
('Red Cross Linz-Stadt (Rotes Kreuz)', (SELECT id FROM category WHERE type = 'RESOURCE' AND slug = 'emergency'),
 'District office of the Austrian Red Cross: ambulance and rescue service, first-aid courses. In an emergency, call 144.',
 'Körnerstraße 28', '4020', 'Linz', '+43 732 7644-203', NULL, 'https://www.roteskreuz.at/ooe', NULL, FALSE, NULL, 10),
('Landespolizeidirektion Oberösterreich', (SELECT id FROM category WHERE type = 'RESOURCE' AND slug = 'emergency'),
 'Police headquarters for Upper Austria. In an emergency or if a person is missing, call 133.',
 'Gruberstraße 35', '4020', 'Linz', '+43 59133 40-0', 'LPD-O@polizei.gv.at', 'https://www.polizei.gv.at/ooe', NULL, FALSE, NULL, 11),
('Police station Nietzschestraße', (SELECT id FROM category WHERE type = 'RESOURCE' AND slug = 'emergency'),
 'Police station in central Linz.',
 'Nietzschestraße 33', '4020', 'Linz', '+43 59133 4589', NULL, NULL, NULL, FALSE, NULL, 12),

-- Healthcare
('Health advice phone 1450', (SELECT id FROM category WHERE type = 'RESOURCE' AND slug = 'healthcare'),
 'Phone health advice around the clock: nurses help you decide where to get the right care. In a life-threatening emergency, call 144.',
 NULL, NULL, NULL, '1450', NULL, NULL, '24/7', FALSE, NULL, 20),
('Kepler University Hospital – Med Campus III', (SELECT id FROM category WHERE type = 'RESOURCE' AND slug = 'healthcare'),
 'Main campus of the Kepler Universitätsklinikum, one of Austria''s largest hospitals.',
 'Krankenhausstraße 9', '4020', 'Linz', '+43 5 7680 83-0', 'kontakt@kepleruniklinikum.at', 'https://www.kepleruniklinikum.at', NULL, FALSE, NULL, 21),
('Kepler University Hospital – Neuromed Campus', (SELECT id FROM category WHERE type = 'RESOURCE' AND slug = 'healthcare'),
 'Neurology and psychiatry campus of the Kepler Universitätsklinikum.',
 'Wagner-Jauregg-Weg 15', '4020', 'Linz', '+43 5 7680 87-0', 'kontakt@kepleruniklinikum.at', 'https://www.kepleruniklinikum.at', NULL, FALSE, NULL, 22),
('Ordensklinikum Linz – Barmherzige Schwestern', (SELECT id FROM category WHERE type = 'RESOURCE' AND slug = 'healthcare'),
 'General hospital in central Linz.',
 'Seilerstätte 4', '4020', 'Linz', '+43 732 7677-0', NULL, NULL, NULL, FALSE, NULL, 23),
('Krankenhaus der Barmherzigen Brüder Linz', (SELECT id FROM category WHERE type = 'RESOURCE' AND slug = 'healthcare'),
 'General hospital in central Linz with an emergency outpatient department.',
 'Seilerstätte 2', '4020', 'Linz', '+43 732 7897-0', 'krankenhaus@bblinz.at', 'https://www.bblinz.at', NULL, FALSE, NULL, 24),
('AUVA Trauma Hospital Linz (Unfallkrankenhaus)', (SELECT id FROM category WHERE type = 'RESOURCE' AND slug = 'healthcare'),
 'Hospital specialising in accidents and injuries, for example after a fall.',
 'Garnisonstraße 7', '4020', 'Linz', '+43 732 69200', NULL, NULL, NULL, FALSE, NULL, 25),

-- Counselling
('Volkshilfe Dementia Service Point Linz', (SELECT id FROM category WHERE type = 'RESOURCE' AND slug = 'counselling'),
 'Advice and support for people with dementia and their relatives (Linz south of the Danube and Linz-Land).',
 'Maderspergerstraße 11, 2nd floor', '4020', 'Linz', '+43 676 8734 1463', NULL, NULL, NULL, FALSE, NULL, 30),
('MAS Alzheimerhilfe – Dementia Service Point Linz Nord/Urfahr', (SELECT id FROM category WHERE type = 'RESOURCE' AND slug = 'counselling'),
 'Advice, psychological assessment and early detection, plus MAS dementia training groups and meetings for relatives.',
 NULL, NULL, 'Linz', NULL, NULL, 'https://www.alzheimerhilfe.at', NULL, FALSE, NULL, 31),
('pro mente Austria', (SELECT id FROM category WHERE type = 'RESOURCE' AND slug = 'counselling'),
 'Austrian umbrella organisation for mental health services; can point you to local counselling.',
 'Johann-Konrad-Vogel-Straße 13', '4020', 'Linz', '+43 732 785397-0', 'office@promenteaustria.at', NULL, NULL, FALSE, NULL, 32),

-- Community
('Red Cross Linz – Home Help & Care', (SELECT id FROM category WHERE type = 'RESOURCE' AND slug = 'community'),
 'Mobile help and care for older people at home, and social services of the Red Cross in Linz.',
 'Körnerstraße 28', '4020', 'Linz', '+43 732 7644-271', NULL, 'https://www.roteskreuz.at/ooe', NULL, FALSE, NULL, 40),

-- Essentials
('Red Cross Linz – Meals on Wheels', (SELECT id FROM category WHERE type = 'RESOURCE' AND slug = 'essentials'),
 'Hot meals delivered to your home (Essen auf Rädern).',
 'Körnerstraße 28', '4020', 'Linz', '+43 732 7644-272', NULL, 'https://www.roteskreuz.at/ooe', NULL, FALSE, NULL, 50),
('Red Cross – Personal Alarm (Rufhilfe)', (SELECT id FROM category WHERE type = 'RESOURCE' AND slug = 'essentials'),
 'Emergency call button for older people living alone: one press connects to help around the clock.',
 'Körnerstraße 28', '4020', 'Linz', '+43 732 7644-182', NULL, 'https://www.roteskreuz.at/ooe', NULL, FALSE, NULL, 51),

-- Guidance
('Upper Austrian Patient and Care Advocacy', (SELECT id FROM category WHERE type = 'RESOURCE' AND slug = 'guidance'),
 'Independent, free advice and help with complaints for patients and people in care (Oö. Patienten- und Pflegevertretung). Consultation days by phone appointment.',
 'Bahnhofplatz 1', '4021', 'Linz', '+43 732 7720-14215', 'ppv.post@ooe.gv.at', NULL, NULL, FALSE, NULL, 60);
