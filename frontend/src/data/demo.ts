// Sample content transcribed from the supplied Figma exports, not backend DTOs.
export const topics = [
  "Introduction and essential information",
  "Guidance, tips and useful practices",
  "Support and wellbeing information",
  "Resources, services and helpful links",
  "Additional information and frequently asked questions",
].map((description, i) => ({
  id: i + 1,
  title: `Topic ${i + 1}`,
  description,
}));
export const resources = [
  { title: "Healthcare Support", category: "Healthcare", tone: "teal" },
  {
    title: "Mental Health & Counselling",
    category: "Counselling",
    tone: "purple",
  },
  { title: "Community Services", category: "Community", tone: "blue" },
  { title: "Emergency Support", category: "Emergency", tone: "red" },
  { title: "Housing & Financial Aid", category: "Essentials", tone: "gold" },
  { title: "Legal & Employment Support", category: "Guidance", tone: "slate" },
];
export const forumCategories = [
  "Caregiving & Daily Care",
  "Memory & Wellbeing",
  "Activities & Engagement",
  "Support & Resources",
  "General Discussion",
];
export interface Discussion {
  id: number;
  author: string;
  time: string;
  category: string;
  title: string;
  details: string;
  replies: string[];
  own?: boolean;
  attachment?: string;
}
export const demoAuthor = "Alex Morgan";
export const discussions: Discussion[] = [
  {
    id: 1,
    author: demoAuthor,
    own: true,
    time: "2 hours ago",
    category: forumCategories[0],
    title: "What are your tips for creating a daily care routine?",
    details:
      "I'm looking for simple ways to make everyday caregiving more manageable. What has worked well for you?",
    replies: [],
  },
  {
    id: 2,
    author: "Sam Taylor",
    time: "3 hours ago",
    category: forumCategories[1],
    title: "How do you encourage meaningful activities at home?",
    details:
      "I'd love to hear ideas for enjoyable activities that help people stay connected and engaged.",
    replies: [],
  },
];
export const campaigns = [
  {
    title: "Support a local community initiative",
    category: "Community",
    description:
      "Help provide essential resources and practical support to people in need.",
    goal: 5000,
    raised: 2100,
  },
  {
    title: "Help fund accessible wellbeing activities",
    category: "Wellbeing",
    description:
      "Contribute towards inclusive activities and connection in the community.",
    goal: 2000,
    raised: 1240,
  },
];
