import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartFrame;
import org.jfree.chart.JFreeChart;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.data.category.DefaultCategoryDataset;

public class ExpenseTracker extends JFrame implements ActionListener {

    String[] dates = new String[200];
    String[] categories = new String[200];
    double[] amounts = new double[200];
    String[] types = new String[200];
    int count = 0;
    double balance = 0;

    JTextField dateField, amountField;
    JComboBox<String> categoryBox;
    JTextArea displayArea;

    JButton addBtn, viewBtn, monthBtn,
            searchBtn, deleteBtn,
            pieBtn, barBtn, balanceBtn;

    Font headingFont = new Font("Montserrat", Font.BOLD, 20);
    Font fieldFont   = new Font("Poppins", Font.PLAIN, 16);
    Font buttonFont  = new Font("Montserrat", Font.BOLD, 16);
    Font displayFont = new Font("JetBrains Mono", Font.PLAIN, 17);

    public ExpenseTracker() {

        setTitle("Expense Tracker");
        setSize(950, 680);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(){
            protected void paintComponent(Graphics g){
                super.paintComponent(g);
                Graphics2D g2=(Graphics2D)g;
                GradientPaint gp=new GradientPaint(
                        0,0,new Color(12,12,12),
                        0,getHeight(),new Color(28,28,28));
                g2.setPaint(gp);
                g2.fillRect(0,0,getWidth(),getHeight());

                g2.setColor(new Color(255,255,255,18));
                g2.setFont(new Font("Montserrat",Font.BOLD,85));
                g2.drawString("Expense Tracker",100,350);
            }
        };

        mainPanel.setLayout(new BorderLayout(20,20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        add(mainPanel);

        JPanel inputCard = createCardPanel(new GridLayout(3,2,15,15));

        inputCard.add(createLabel("Date (DD-MM-YYYY):"));
        dateField = createTextField();
        inputCard.add(dateField);

        inputCard.add(createLabel("Category:"));
        String[] cats={"Food","Travel","Shopping","Bills",
                "Salary","Investment","Other"};
        categoryBox=new JComboBox<>(cats);
        categoryBox.setFont(fieldFont);
        inputCard.add(categoryBox);

        inputCard.add(createLabel("Amount:"));
        amountField=createTextField();
        inputCard.add(amountField);

        mainPanel.add(inputCard,BorderLayout.NORTH);

        displayArea=new JTextArea();
        displayArea.setFont(displayFont);
        displayArea.setBackground(new Color(18,18,18));
        displayArea.setForeground(new Color(0,255,170));
        JScrollPane scroll=new JScrollPane(displayArea);

        JPanel displayCard=createCardPanel(new BorderLayout());
        displayCard.add(scroll);
        mainPanel.add(displayCard,BorderLayout.CENTER);

        JPanel btnPanel=createCardPanel(new GridLayout(3,3,15,15));

        addBtn=createGlossyButton("Add",new Color(0,200,150));
        viewBtn=createGlossyButton("View All",new Color(33,150,243));
        monthBtn=createGlossyButton("View By Month",new Color(255,193,7));
        searchBtn=createGlossyButton("Search",new Color(156,39,176));
        deleteBtn=createGlossyButton("Delete",new Color(244,67,54));
        pieBtn=createGlossyButton("Pie Chart",new Color(255,87,34));
        barBtn=createGlossyButton("Expense vs Income",new Color(0,188,212));
        balanceBtn=createGlossyButton("View Balance",new Color(76,175,80));

        btnPanel.add(addBtn);
        btnPanel.add(viewBtn);
        btnPanel.add(monthBtn);
        btnPanel.add(searchBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(pieBtn);
        btnPanel.add(barBtn);
        btnPanel.add(balanceBtn);

        mainPanel.add(btnPanel,BorderLayout.SOUTH);

        addBtn.addActionListener(this);
        viewBtn.addActionListener(this);
        monthBtn.addActionListener(this);
        searchBtn.addActionListener(this);
        deleteBtn.addActionListener(this);
        pieBtn.addActionListener(this);
        barBtn.addActionListener(this);
        balanceBtn.addActionListener(this);
    }

    // ===== FLOATING GLASS CARD =====
    JPanel createCardPanel(LayoutManager layout){

        JPanel panel=new JPanel(layout){

            float offset=0;
            Timer timer;

            {
                timer=new Timer(40,e->{
                    offset+=0.05;
                    repaint();
                });
                timer.start();
            }

            protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                int w=getWidth();
                int h=getHeight();

                int floatY=(int)(Math.sin(offset)*6);
                g2.translate(0,floatY);

                g2.setColor(new Color(255,255,255,25));
                g2.fillRoundRect(0,0,w,h,25,25);

                g2.setColor(new Color(255,255,255,60));
                g2.drawRoundRect(0,0,w-1,h-1,25,25);

                GradientPaint shine=new GradientPaint(
                        0,0,new Color(255,255,255,70),
                        0,h/2,new Color(255,255,255,0));
                g2.setPaint(shine);
                g2.fillRoundRect(0,0,w,h/2,25,25);

                g2.dispose();
                super.paintComponent(g);
            }
        };

        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        return panel;
    }

    JLabel createLabel(String text){
        JLabel label=new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(headingFont);
        return label;
    }

    JTextField createTextField(){
        JTextField field=new JTextField();
        field.setFont(fieldFont);
        return field;
    }

    JButton createGlossyButton(String text,Color baseColor){

        JButton btn=new JButton(text){
            protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                int w=getWidth();
                int h=getHeight();

                GradientPaint gp=new GradientPaint(
                        0,0,baseColor.brighter(),
                        0,h,baseColor.darker());
                g2.setPaint(gp);
                g2.fillRoundRect(0,0,w,h,18,18);

                GradientPaint shine=new GradientPaint(
                        0,0,new Color(255,255,255,120),
                        0,h/2,new Color(255,255,255,0));
                g2.setPaint(shine);
                g2.fillRoundRect(0,0,w,h/2,18,18);

                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setForeground(Color.WHITE);
        btn.setFont(buttonFont);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return btn;
    }

    public void actionPerformed(ActionEvent e){
        if(e.getSource()==addBtn) addTransaction();
        else if(e.getSource()==viewBtn) viewTransactions();
        else if(e.getSource()==monthBtn) viewByMonth();
        else if(e.getSource()==searchBtn) searchTransaction();
        else if(e.getSource()==deleteBtn) deleteTransaction();
        else if(e.getSource()==pieBtn) showPieChart();
        else if(e.getSource()==barBtn) showBarChart();
        else if(e.getSource()==balanceBtn) viewBalance();
    }

    // ================= ADD =================
    void addTransaction(){
        String date=dateField.getText();
        String category=categoryBox.getSelectedItem().toString();

        if(!date.matches("\\d{2}-\\d{2}-\\d{4}")){
            JOptionPane.showMessageDialog(this,"Enter date in DD-MM-YYYY format");
            return;
        }

        double amount=Double.parseDouble(amountField.getText());

        String[] options={"Income","Expense"};
        int choice=JOptionPane.showOptionDialog(this,"Select type","Type",
                JOptionPane.DEFAULT_OPTION,JOptionPane.QUESTION_MESSAGE,
                null,options,options[0]);

        if(choice==1 && amount>balance){
            JOptionPane.showMessageDialog(this,"Insufficient balance");
            return;
        }

        if(choice==0) balance+=amount;
        else balance-=amount;

        dates[count]=date;
        categories[count]=category;
        amounts[count]=amount;
        types[count]=(choice==0)?"Income":"Expense";
        count++;
    }

    void viewTransactions(){
        displayArea.setText("");
        for(int i=0;i<count;i++)
            displayArea.append(dates[i]+" | "+categories[i]+" | "+types[i]+" | ₹"+amounts[i]+"\n");
    }

    void viewByMonth(){
        String month=JOptionPane.showInputDialog(this,"Enter month (01-12)");
        displayArea.setText("");
        for(int i=0;i<count;i++)
            if(dates[i].substring(3,5).equals(month))
                displayArea.append(dates[i]+" | "+categories[i]+" | ₹"+amounts[i]+"\n");
    }

    void searchTransaction(){
        String date=JOptionPane.showInputDialog(this,"Enter Date");
        String cat=JOptionPane.showInputDialog(this,"Enter Category");
        displayArea.setText("");
        for(int i=0;i<count;i++)
            if(dates[i].equals(date)&&categories[i].equalsIgnoreCase(cat))
                displayArea.append(dates[i]+" | ₹"+amounts[i]+"\n");
    }

    void deleteTransaction(){
        String date=JOptionPane.showInputDialog(this,"Enter Date");
        for(int i=0;i<count;i++)
            if(dates[i].equals(date)){
                for(int j=i;j<count-1;j++){
                    dates[j]=dates[j+1];
                    categories[j]=categories[j+1];
                    amounts[j]=amounts[j+1];
                    types[j]=types[j+1];
                }
                count--;break;
            }
    }

    void viewBalance(){
        JOptionPane.showMessageDialog(this,"Current Balance: ₹"+balance);
    }

    // ================= PIE FIXED =================
    void showPieChart(){

        DefaultPieDataset dataset=new DefaultPieDataset();

        for(int i=0;i<count;i++){

            if(types[i].equals("Expense")){

                boolean exists=false;

                for(int j=0;j<dataset.getItemCount();j++){
                    if(dataset.getKey(j).equals(categories[i])){
                        double oldVal=dataset.getValue(j).doubleValue();
                        dataset.setValue(categories[i],oldVal+amounts[i]);
                        exists=true;
                        break;
                    }
                }

                if(!exists){
                    dataset.setValue(categories[i],amounts[i]);
                }
            }
        }

        if(dataset.getItemCount()==0){
            JOptionPane.showMessageDialog(this,"No expense data");
            return;
        }

        JFreeChart chart=ChartFactory.createPieChart(
                "Expense Distribution",dataset,true,true,false);

        new ChartFrame("Pie Chart",chart).setVisible(true);
    }

    void showBarChart(){
        String[] options={"View By Month","View By Year"};
        int choice=JOptionPane.showOptionDialog(this,"Select view type",
                "Chart Option",JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,null,options,options[0]);
        if(choice==-1)return;
        if(choice==0)showMonthChart();
        else showYearChart();
    }

    void showMonthChart(){
        double income[]=new double[12];
        double expense[]=new double[12];

        for(int i=0;i<count;i++){
            int m=Integer.parseInt(dates[i].substring(3,5))-1;
            if(types[i].equals("Income")) income[m]+=amounts[i];
            else expense[m]+=amounts[i];
        }

        String months[]={"Jan","Feb","Mar","Apr","May","Jun",
                "Jul","Aug","Sep","Oct","Nov","Dec"};

        DefaultCategoryDataset dataset=new DefaultCategoryDataset();

        for(int i=0;i<12;i++){
            dataset.addValue(income[i],"Income",months[i]);
            dataset.addValue(expense[i],"Expense",months[i]);
        }

        JFreeChart chart=ChartFactory.createBarChart(
                "Monthwise Income vs Expense","Month","Amount",dataset);

        new ChartFrame("Bar Chart",chart).setVisible(true);
    }

    void showYearChart(){
        HashMap<String,Double> incomeMap=new HashMap<>();
        HashMap<String,Double> expenseMap=new HashMap<>();

        for(int i=0;i<count;i++){
            String year=dates[i].substring(6,10);

            if(types[i].equals("Income"))
                incomeMap.put(year,
                        incomeMap.getOrDefault(year,0.0)+amounts[i]);
            else
                expenseMap.put(year,
                        expenseMap.getOrDefault(year,0.0)+amounts[i]);
        }

        DefaultCategoryDataset dataset=new DefaultCategoryDataset();

        for(String year:incomeMap.keySet())
            dataset.addValue(incomeMap.get(year),"Income",year);

        for(String year:expenseMap.keySet())
            dataset.addValue(expenseMap.get(year),"Expense",year);

        JFreeChart chart=ChartFactory.createBarChart(
                "Yearwise Income vs Expense","Year","Amount",dataset);

        new ChartFrame("Year Chart",chart).setVisible(true);
    }

    public static void main(String[] args){
        new ExpenseTracker().setVisible(true);
    }
}