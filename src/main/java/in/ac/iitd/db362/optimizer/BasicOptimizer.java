package in.ac.iitd.db362.optimizer;

import in.ac.iitd.db362.catalog.Catalog;
import in.ac.iitd.db362.api.PlanPrinter;
import in.ac.iitd.db362.operators.ComparisonPredicate;
import in.ac.iitd.db362.operators.FilterOperator;
import in.ac.iitd.db362.operators.JoinOperator;
import in.ac.iitd.db362.operators.Operator;
import in.ac.iitd.db362.operators.ProjectOperator;
import in.ac.iitd.db362.operators.ScanOperator;
import in.ac.iitd.db362.operators.SinkOperator;
import java.util.ArrayList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * A basic optimizer implementation. Feel free and be creative in designing your optimizer.
 * Do not change the constructor. Use the catalog for various statistics that are available.
 * For everything in your optimization logic, you are free to do what ever you want.
 * Make sure to write efficient code!
 */
public class BasicOptimizer implements Optimizer {

    // Do not remove or rename logger
    protected final Logger logger = LogManager.getLogger(this.getClass());

    // Do not remove or rename catalog. You'll need it in your optimizer
    private final Catalog catalog;

    /**
     * DO NOT CHANGE THE CONSTRUCTOR!
     *
     * @param catalog
     */
    public BasicOptimizer(Catalog catalog) {
        this.catalog = catalog;
    }

    /**
     * Basic optimization that currently does not modify the plan. Your goal is to come up with
     * an optimization strategy that should find an optimal plan. Come up with your own ideas or adopt the ones
     * discussed in the lecture to efficiently enumerate plans, a search strategy along with a cost model.
     *
     * @param plan The original query plan.
     * @return The (possibly) optimized query plan.
     */
    //  private Operator optimize_join(Operator old)
    // {
    //     if(old instanceof ScanOperator) return old;
    //     else if(old instanceof JoinOperator)
    //     {
    //         JoinOperator jop=(JoinOperator) old;
    //         EqualityJoinPredicate joinPredicate=(EqualityJoinPredicate) jop.getPredicate();

    //         String leftCol=joinPredicate.getLeftColumn();
    //         String rightCol=joinPredicate.getRightColumn();
    //         TableStatistics leftTable=catalog.getTableStatistics(catalog.getTableForColumn(leftCol));
    //         TableStatistics rightTable=catalog.getTableStatistics(catalog.getTableForColumn(rightCol));
    //         int leftRows=leftTable.getNumRows();
    //         int rightRows=rightTable.getNumRows();
    //         Operator optimLeftOp=optimize_join(jop.getLeftChild());
    //         Operator optimRightOp=optimize_join(jop.getRightChild());

    //         JoinOperator new_jop;
            
    //         if(leftRows>rightRows)
    //         {
    //             EqualityJoinPredicate newJoinPredicate=new EqualityJoinPredicate(rightCol,leftCol);
    //             new_jop=new JoinOperator(optimRightOp, optimLeftOp,newJoinPredicate);
    //         }
    //         else
    //         {
    //             new_jop=new JoinOperator(optimLeftOp, optimRightOp, joinPredicate);
    //         }
    //         return new_jop;
    //     }
    //     else if(old instanceof SinkOperator)
    //     {
    //         SinkOperator oldcast=(SinkOperator) old;
    //         Operator optim_child =optimize_join(oldcast.getChild());
    //         SinkOperator newop=new SinkOperator(optim_child, oldcast.getOutputFile());
    //         return newop;
    //     }
    //     else if(old instanceof FilterOperator)
    //     {
    //         FilterOperator oldcast=(FilterOperator) old;
    //         Operator optim_child =optimize_join(oldcast.getChild());
    //         FilterOperator newop=new FilterOperator(optim_child, oldcast.getPredicate());
    //         return newop;
    //     }
    //     else if(old instanceof ProjectOperator)
    //     {
    //         ProjectOperator oldcast=(ProjectOperator) old;
    //         Operator optim_child =optimize_join(oldcast.getChild());
    //         ProjectOperator newop=new ProjectOperator(optim_child,oldcast.getProjectedColumns(),oldcast.isDistinct());
    //         return newop;
    //     }
    //     return null;
    // }

    public Operator getchildofchild(Operator node)
    {
        assert node instanceof FilterOperator;
        return ((FilterOperator) node).getChild();
    }
    public Operator detachFilter(ArrayList<Operator> dFilOps, Operator plan, ArrayList<Boolean> isleaf)
    {
        if(plan instanceof ScanOperator)
        {
            // System.out.println("dfilops is "+dFilOps);
            Operator att=attachFilter(plan, dFilOps, 0);
            // System.out.println("in scan operator the returned node is");
            // System.out.println(PlanPrinter.getPlanString(att));
            isleaf.add(0, true);
            return att;
        }
        else if(plan instanceof FilterOperator)
        {
            FilterOperator oldcast=(FilterOperator) plan;
            dFilOps.add(plan);
            Operator child=detachFilter(dFilOps,oldcast.getChild(),isleaf);
            dFilOps.remove(plan);
            FilterOperator newnode;
            if(child instanceof FilterOperator && (!isleaf.get(0)))
            {
                newnode=new FilterOperator(getchildofchild(child), oldcast.getPredicate());
            }
            else
            {
                newnode=new FilterOperator(child, oldcast.getPredicate());
            }
            isleaf.add(0,false);
            return newnode;
        }
        else if(plan instanceof ProjectOperator)
        {
            ProjectOperator oldcast=(ProjectOperator) plan;
            Operator child=detachFilter(dFilOps,oldcast.getChild(),isleaf);
            ProjectOperator newnode;
            if(child instanceof FilterOperator && (!isleaf.get(0)))
            {
                newnode=new ProjectOperator(getchildofchild(child), oldcast.getProjectedColumns(), oldcast.isDistinct());
            }
            else
            {
                newnode=new ProjectOperator(child, oldcast.getProjectedColumns(), oldcast.isDistinct());
            }
            isleaf.add(0,false);
            return newnode;
        }
        else if(plan instanceof JoinOperator)
        {
            JoinOperator oldcast=(JoinOperator) plan;
            Operator leftChild=detachFilter(dFilOps,oldcast.getLeftChild(),isleaf);
            Operator rightChild=detachFilter(dFilOps,oldcast.getRightChild(),isleaf);
            JoinOperator newnode;
            Operator newleftChild=leftChild,newRightChild=rightChild;
            if(newleftChild instanceof FilterOperator && (!isleaf.get(0)))
            {
                newleftChild=getchildofchild(leftChild);
            }
            if(newRightChild instanceof FilterOperator && (!isleaf.get(0)))
            {
                newRightChild=getchildofchild(rightChild);
            }
            // System.out.println("in join returned newleft is");
            // System.out.println(PlanPrinter.getPlanString(newleftChild));
            // System.out.println("in join returned newright is");
            // System.out.println(PlanPrinter.getPlanString(newRightChild));
            newnode=new JoinOperator(newleftChild, newRightChild, oldcast.getPredicate());
            isleaf.add(0,false);
            return newnode;
        }
        else if(plan instanceof SinkOperator)
        {
            SinkOperator oldcast=(SinkOperator) plan;
            Operator child=detachFilter(dFilOps,oldcast.getChild(),isleaf);
            SinkOperator newnode;
            if(child instanceof FilterOperator && (!isleaf.get(0)))
            {
                newnode=new SinkOperator(getchildofchild(child), oldcast.getOutputFile());
            }
            else
            {
                newnode=new SinkOperator(child, oldcast.getOutputFile());
            }
            isleaf.add(0,false);
            return newnode;
        }
        isleaf.add(0,false);
        return null;
    }

    // public Operator createNewParent(Operator parent,Operator child, int lor)
    // {
    //     if(parent instanceof SinkOperator)
    //     {
    //         SinkOperator oldcast=(SinkOperator) parent;
    //         return new SinkOperator(child,oldcast.getOutputFile());
    //     }
    //     else if(parent instanceof FilterOperator)
    //     {
    //         FilterOperator oldcast=(FilterOperator) parent;
    //         return new FilterOperator(child, oldcast.getPredicate());
    //     }
    //     else if(parent instanceof ProjectOperator)
    //     {
    //         ProjectOperator oldcast=(ProjectOperator) parent;
    //         return new ProjectOperator(child,oldcast.getProjectedColumns(),oldcast.isDistinct());
    //     }
    //     else if(parent instanceof JoinOperator)
    //     {
    //         JoinOperator oldcast=(JoinOperator) parent;
    //         if(lor==1) return new JoinOperator(child, oldcast.getRightChild(), oldcast.getPredicate());
    //         else if(lor==2) return new JoinOperator(oldcast.getLeftChild(), child, oldcast.getPredicate());
    //     }
    //     return null;
    // }
    public boolean compareobjs(Object minv,Object maxv,Object v)
    {
        // System.out.println("insts are "+minv.getClass()+" "+maxv.getClass()+" "+v.getClass());
        // System.out.println("vals are "+minv+" "+maxv+" "+v);
        if(v instanceof Integer)
        {
            if(maxv instanceof Integer)
            {
                int miv=(Integer) minv;int mav=(Integer) maxv;int vv=(Integer) v;
                return ((miv<=vv)&&(vv<=mav));
            }
            else if(maxv instanceof Double)
            {
                double miv=(Double) minv;double mav=(Double) maxv;int vv=(Integer) v;
                return ((miv<=vv)&&(vv<=mav));
            }
        }
        else if(v instanceof Double)
        {
            if(maxv instanceof Double)
            {
                double miv=(Double) minv;double mav=(Double) maxv;double vv=(Double) v;
                return ((miv<=vv)&&(vv<=mav));
            }
            else if(maxv instanceof Integer)
            {
                int miv=(Integer) minv;int mav=(Integer) maxv;double vv=(Double) v;
                return ((miv<=vv)&&(vv<=mav));
            }
        }
        else if(v instanceof String && maxv instanceof String)
        {
            String miv=(String) minv;String mav=(String) maxv;String vv=(String) v;
            return ((miv.compareTo(vv)<=0)&&(vv.compareTo(mav)<=0));
        }
        return true;
    }
    public Operator attachFilter(Operator node,ArrayList<Operator> dFilOps, int lor)
    {
        if(node instanceof ScanOperator)
        {
            String scanOpFP=((ScanOperator) node).getFilePath(); //operator filepath
            // System.out.println("filepath of scan is "+scanOpFP);
            ArrayList<Operator> nikhil=new ArrayList<>();
            ArrayList<Boolean> faulty=new ArrayList<>();
            for(int i=0;i<dFilOps.size();i++)
            {
                FilterOperator filOp=(FilterOperator) dFilOps.get(i);
                assert filOp.getPredicate() instanceof ComparisonPredicate;
                String column=(((ComparisonPredicate) filOp.getPredicate()).getLeftOperand()).toString();
                String tableFP=catalog.getTableForColumn(column); //table name

                Object minval=catalog.getTableStatistics(tableFP).getColumnStatistics(column).getMin();
                Object maxval=catalog.getTableStatistics(tableFP).getColumnStatistics(column).getMax();
                Object val=(((ComparisonPredicate) filOp.getPredicate()).getRightOperand());
                if(tableFP.equals(scanOpFP)) //checks if table and scan operator's table are same
                {
                    //dont add if the value is less than min or greater than max.
                    if(compareobjs(minval, maxval, val)) faulty.add(false);
                    else faulty.add(true);
                    // faulty.add(false);
                    nikhil.add(filOp);
                }
            }
            Operator prev=new ScanOperator(scanOpFP),curr=null;
            assert faulty.size()==nikhil.size();
            for(int i=0;i<nikhil.size();i++)
            {
                FilterOperator filOper=(FilterOperator) nikhil.get(i);
                curr=new FilterOperator(prev, filOper.getPredicate());
                ((FilterOperator) curr).setfaulty(faulty.get(i));
                prev=curr;
            }
            return prev;
            //mod starts
        }
        // else if(node instanceof FilterOperator)
        // {
        //     FilterOperator oldcast=(FilterOperator) node;
        //     Operator newchild=attachFilter(oldcast.getChild(), dFilOps,0);
        //     FilterOperator newnode=new FilterOperator(newchild, oldcast.getPredicate());
        //     return newnode;
        // }
        // else if(node instanceof ProjectOperator)
        // {
        //     ProjectOperator oldcast=(ProjectOperator) node;
        //     Operator newchild=attachFilter(oldcast.getChild(), dFilOps,0);
        //     ProjectOperator newnode=new ProjectOperator(newchild, oldcast.getProjectedColumns(), oldcast.isDistinct());
        //     return newnode;
        // }
        // else if(node instanceof JoinOperator)
        // {
        //     JoinOperator oldcast=(JoinOperator) node;
        //     Operator newchildL=attachFilter(oldcast.getLeftChild(), dFilOps,1);
        //     Operator newchildR=attachFilter(oldcast.getRightChild(), dFilOps,2);
        //     JoinOperator newnode=new JoinOperator(newchildL, newchildR, oldcast.getPredicate());
        //     return newnode;
        // }
        // else if(node instanceof SinkOperator)
        // {
        //     SinkOperator oldcast=(SinkOperator) node;
        //     Operator newchild=attachFilter(oldcast.getChild(), dFilOps,0);
        //     SinkOperator newnode=new SinkOperator(newchild, oldcast.getOutputFile());
        //     return newnode;
        // }
        else
        {
            System.out.println("yoyo elli future midha focus chey");
            return null;
        }
        // return null;
    }
    
    @Override
    public Operator optimize(Operator plan) {
        logger.info("Optimizing Plan:\n{}", PlanPrinter.getPlanString(plan));
        // TODO: Implement me!
        // For now, we simply return the plan unmodified.
        // return plan;

        ArrayList<Operator> detFilOps=new ArrayList<>();
        ArrayList<Boolean> isleaf=new ArrayList<>();
        isleaf.add(false);
        Operator detPlan=detachFilter(detFilOps,plan,isleaf);
        // System.out.println("detached filter plan is");
        // System.out.println(PlanPrinter.getPlanString(myop));
        // System.out.println("detached filter ops are");
        // for(int i=0;i<detFilOps.size();i++)
        // {
        //     FilterOperator conv=(FilterOperator) detFilOps.get(i);
        //     System.out.println(conv.getPredicate());
        // }
        // Operator attPlan=attachFilter(detPlan, detFilOps,0);
        // System.out.println("attached plan is");
        // System.out.println(PlanPrinter.getPlanString(attplan));
        return detPlan;
        // Operator newplan=optimize_join(plan);
        // return newplan;

    }
}
